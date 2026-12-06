package com.baverika.r_watch.data.repository

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.model.EpisodeModel
import com.baverika.r_watch.data.model.SeasonModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

data class EpisodeWithProgress(
    val episode: EpisodeModel,
    val watched: Boolean,
    val watchedAt: Long?,
    val isNext: Boolean
)

data class SeasonWithProgress(
    val season: SeasonModel,
    val episodes: List<EpisodeWithProgress>,
    val watchedCount: Int,
    val totalCount: Int
)

data class SeriesProgressSummary(
    val watchedEpisodes: Int,
    val totalEpisodes: Int,
    val remainingEpisodes: Int,
    val percentageComplete: Int, // 0 - 100
    val nextEpisode: EpisodeModel?,
    val watchedEpisodeIds: Set<String> = emptySet()
)

class EpisodeRepository(
    private val mediaDao: MediaDao,
    private val seasonEpisodeDao: SeasonEpisodeDao,
    private val userMediaDao: UserMediaDao
) {
    fun observeWatchedEpisodesCount(): Flow<Int> = seasonEpisodeDao.observeTotalWatchedEpisodes()

    suspend fun getSeriesProgress(userMediaId: String, mediaId: String): SeriesProgressSummary {
        val allEpisodes = mediaDao.getAllEpisodesForMedia(mediaId)
        val progressList = seasonEpisodeDao.getEpisodeProgressListForUserMedia(userMediaId)
        val progressMap = progressList.associateBy { it.episodeId }

        val watchedSet = progressList
            .filter { it.watched }
            .map { it.episodeId }
            .toSet()

        val watchedCount = allEpisodes.count { ep ->
            watchedSet.contains(ep.id)
        }

        val totalCount = allEpisodes.size
        val remaining = (totalCount - watchedCount).coerceAtLeast(0)
        val percentage = if (totalCount > 0) ((watchedCount.toDouble() / totalCount) * 100).toInt() else 0

        val nextEpEntity = allEpisodes.firstOrNull { ep ->
            !watchedSet.contains(ep.id)
        }

        val nextEpisodeModel = nextEpEntity?.let { ep ->
            EpisodeModel(
                id = ep.id,
                seasonId = ep.seasonId,
                mediaId = ep.mediaId,
                providerId = ep.providerId,
                seasonNumber = ep.seasonNumber,
                episodeNumber = ep.episodeNumber,
                name = ep.name,
                overview = ep.overview,
                airDate = ep.airDate,
                runtime = ep.runtime
            )
        }

        return SeriesProgressSummary(
            watchedEpisodes = watchedCount,
            totalEpisodes = totalCount,
            remainingEpisodes = remaining,
            percentageComplete = percentage,
            nextEpisode = nextEpisodeModel,
            watchedEpisodeIds = watchedSet
        )
    }

    suspend fun toggleEpisodeWatched(userMediaId: String, episodeId: String, watched: Boolean) {
        val now = System.currentTimeMillis()
        val existingProgress = seasonEpisodeDao.getProgressForEpisode(userMediaId, episodeId)

        if (existingProgress != null) {
            seasonEpisodeDao.updateEpisodeProgress(
                userMediaId = userMediaId,
                episodeId = episodeId,
                watched = watched,
                watchedAt = if (watched) now else null
            )
        } else {
            seasonEpisodeDao.insertEpisodeProgress(
                EpisodeProgressEntity(
                    id = UUID.randomUUID().toString(),
                    userMediaId = userMediaId,
                    episodeId = episodeId,
                    watched = watched,
                    watchedAt = if (watched) now else null
                )
            )
        }

        // Auto-update user series status intelligently
        syncSeriesStatusAfterEpisodeChange(userMediaId, watched, now)
    }

    suspend fun toggleSeasonWatched(userMediaId: String, seasonId: String, watched: Boolean) {
        val now = System.currentTimeMillis()

        // Ensure all episode progress entities exist for this season
        val seasonEpisodes = mediaDao.getEpisodesListForSeason(seasonId)

        for (ep in seasonEpisodes) {
            val existing = seasonEpisodeDao.getProgressForEpisode(userMediaId, ep.id)
            if (existing == null) {
                seasonEpisodeDao.insertEpisodeProgress(
                    EpisodeProgressEntity(
                        id = UUID.randomUUID().toString(),
                        userMediaId = userMediaId,
                        episodeId = ep.id,
                        watched = watched,
                        watchedAt = if (watched) now else null
                    )
                )
            }
        }

        seasonEpisodeDao.updateSeasonProgress(
            userMediaId = userMediaId,
            seasonId = seasonId,
            watched = watched,
            watchedAt = if (watched) now else null
        )

        syncSeriesStatusAfterEpisodeChange(userMediaId, watched, now)
    }

    private suspend fun syncSeriesStatusAfterEpisodeChange(
        userMediaId: String,
        watched: Boolean,
        now: Long
    ) {
        val userMedia = userMediaDao.getUserMediaById(userMediaId) ?: return
        val summary = getSeriesProgress(userMediaId, userMedia.mediaId)

        val updated = when {
            summary.watchedEpisodes == summary.totalEpisodes && summary.totalEpisodes > 0 -> {
                userMedia.copy(
                    status = WatchStatus.WATCHED.name,
                    dateStarted = userMedia.dateStarted ?: now,
                    dateCompleted = userMedia.dateCompleted ?: now,
                    updatedAt = now
                )
            }
            !watched && (userMedia.status == WatchStatus.WATCHED.name || userMedia.status == WatchStatus.WATCHING.name) -> {
                val nextStatus = if (summary.watchedEpisodes > 0) WatchStatus.WATCHING else WatchStatus.PLAN_TO_WATCH
                userMedia.copy(
                    status = nextStatus.name,
                    dateCompleted = null,
                    updatedAt = now
                )
            }
            watched && summary.watchedEpisodes > 0 && userMedia.status == WatchStatus.PLAN_TO_WATCH.name -> {
                userMedia.copy(
                    status = WatchStatus.WATCHING.name,
                    dateStarted = userMedia.dateStarted ?: now,
                    updatedAt = now
                )
            }
            else -> userMedia.copy(updatedAt = now)
        }

        userMediaDao.updateUserMedia(updated)
    }
}
