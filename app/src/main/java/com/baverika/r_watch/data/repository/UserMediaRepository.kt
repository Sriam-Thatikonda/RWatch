package com.baverika.r_watch.data.repository

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.data.model.MediaItemModel
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed class AddToLibraryResult {
    data class Success(val userMediaId: String) : AddToLibraryResult()
    data class AlreadyExists(val existingUserMedia: UserMediaWithMedia) : AddToLibraryResult()
}

class UserMediaRepository(
    private val userMediaDao: UserMediaDao,
    private val mediaDao: MediaDao,
    private val seasonEpisodeDao: SeasonEpisodeDao,
    private val mediaRepository: MediaRepository
) {
    suspend fun addToLibrary(
        mediaModel: MediaItemModel,
        initialStatus: WatchStatus = WatchStatus.PLAN_TO_WATCH
    ): AddToLibraryResult {
        // 1. Requirement #11: Check duplicate by provider, provider_id, and media_type
        val existing = userMediaDao.findExistingUserMedia(
            provider = mediaModel.provider,
            providerId = mediaModel.providerId,
            mediaType = mediaModel.mediaType
        )
        if (existing != null) {
            return AddToLibraryResult.AlreadyExists(existing)
        }

        // 2. Ensure media metadata is cached in local DB
        mediaRepository.saveMediaModelToLocal(mediaModel)

        // 3. Create UserMedia entity
        val now = System.currentTimeMillis()
        val userMediaId = UUID.randomUUID().toString()
        val newUserMedia = UserMediaEntity(
            id = userMediaId,
            mediaId = mediaModel.id,
            status = initialStatus.name,
            dateAdded = now,
            dateStarted = if (initialStatus == WatchStatus.WATCHING || initialStatus == WatchStatus.WATCHED) now else null,
            dateCompleted = if (initialStatus == WatchStatus.WATCHED) now else null,
            createdAt = now,
            updatedAt = now
        )

        userMediaDao.insertUserMedia(newUserMedia)

        // 4. If TV series, ensure episode progress records exist for all cached episodes
        if (mediaModel.mediaType == "SERIES") {
            initializeEpisodeProgressForMedia(mediaModel.id, userMediaId)
        }

        return AddToLibraryResult.Success(userMediaId)
    }

    suspend fun initializeEpisodeProgressForMedia(mediaId: String, userMediaId: String) {
        val episodes = mediaDao.getAllEpisodesForMedia(mediaId)
        if (episodes.isNotEmpty()) {
            val progressEntities = episodes.map { ep ->
                EpisodeProgressEntity(
                    id = UUID.randomUUID().toString(),
                    userMediaId = userMediaId,
                    episodeId = ep.id,
                    watched = false,
                    watchedAt = null
                )
            }
            seasonEpisodeDao.insertEpisodeProgressList(progressEntities)
        }
    }

    suspend fun updateWatchStatus(userMediaId: String, newStatus: WatchStatus) {
        val current = userMediaDao.getUserMediaById(userMediaId) ?: return
        val now = System.currentTimeMillis()

        val updatedDateStarted = when {
            newStatus == WatchStatus.WATCHING || newStatus == WatchStatus.WATCHED -> {
                current.dateStarted ?: now
            }
            else -> current.dateStarted
        }

        val updatedDateCompleted = when (newStatus) {
            WatchStatus.WATCHED -> current.dateCompleted ?: now
            else -> null // Consistent handling if changed away from WATCHED
        }

        val updated = current.copy(
            status = newStatus.name,
            dateStarted = updatedDateStarted,
            dateCompleted = updatedDateCompleted,
            updatedAt = now
        )

        userMediaDao.updateUserMedia(updated)
    }

    suspend fun updatePersonalRating(userMediaId: String, rating: Float?) {
        val current = userMediaDao.getUserMediaById(userMediaId) ?: return
        val validRating = rating?.coerceIn(1.0f, 10.0f)
        userMediaDao.updateUserMedia(current.copy(personalRating = validRating, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateNotes(userMediaId: String, notes: String?) {
        val current = userMediaDao.getUserMediaById(userMediaId) ?: return
        userMediaDao.updateUserMedia(current.copy(notes = notes, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteFromLibrary(userMediaId: String) {
        userMediaDao.deleteUserMedia(userMediaId)
    }

    suspend fun findExistingUserMedia(provider: String, providerId: Long, mediaType: String): UserMediaWithMedia? {
        return userMediaDao.findExistingUserMedia(provider, providerId, mediaType)
    }

    fun getAllUserMedia(): Flow<List<UserMediaWithMedia>> {
        return userMediaDao.getAllUserMediaWithMedia()
    }

    fun getUserMediaByStatus(status: WatchStatus): Flow<List<UserMediaWithMedia>> {
        return userMediaDao.getUserMediaByStatus(status.name)
    }

    suspend fun getUserMediaWithMediaByMediaId(mediaId: String): UserMediaWithMedia? {
        return userMediaDao.getUserMediaWithMediaByMediaId(mediaId)
    }

    suspend fun getUserMediaById(id: String): UserMediaEntity? {
        return userMediaDao.getUserMediaById(id)
    }
}
