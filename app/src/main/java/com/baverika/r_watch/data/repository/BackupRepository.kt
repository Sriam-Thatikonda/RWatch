package com.baverika.r_watch.data.repository

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.SeasonEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// Readable JSON Backup Data Models
data class ReadableEpisodeItem(
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("name") val name: String,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("watched") val watched: Boolean = false,
    @SerializedName("watched_at") val watchedAt: String? = null
)

data class ReadableSeasonItem(
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("name") val name: String,
    @SerializedName("episodes") val episodes: List<ReadableEpisodeItem> = emptyList()
)

data class ReadableMediaItem(
    @SerializedName("title") val title: String,
    @SerializedName("media_type") val mediaType: String, // "MOVIE" or "SERIES"
    @SerializedName("year") val year: Int? = null,
    @SerializedName("status") val status: String, // "Plan to Watch", "Watching", "Watched", etc.
    @SerializedName("personal_rating") val personalRating: Float? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("provider") val provider: String = "tmdb",
    @SerializedName("provider_id") val providerId: Long = 0,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("rating") val rating: Float? = null,
    @SerializedName("director") val director: String? = null,
    @SerializedName("cast") val cast: String? = null,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("date_added") val dateAdded: String? = null,
    @SerializedName("date_started") val dateStarted: String? = null,
    @SerializedName("date_completed") val dateCompleted: String? = null,
    @SerializedName("seasons") val seasons: List<ReadableSeasonItem>? = null
)

data class ReadableRWatchBackup(
    @SerializedName("app") val app: String = "R-Watch",
    @SerializedName("format") val format: String = "rwatch",
    @SerializedName("version") val version: Int = 2,
    @SerializedName("exported_at") val exportedAt: String = "",
    @SerializedName("total_items") val totalItems: Int = 0,
    @SerializedName("library") val library: List<ReadableMediaItem> = emptyList()
)

// Legacy Version 1 Raw Database Backup Data Models (for backwards compatibility)
data class RWatchBackupData(
    @SerializedName("format") val format: String = "rwatch",
    @SerializedName("version") val version: Int = 1,
    @SerializedName("exported_at") val exportedAt: Long = System.currentTimeMillis(),
    @SerializedName("user_media") val userMedia: List<UserMediaEntity> = emptyList(),
    @SerializedName("episode_progress") val episodeProgress: List<EpisodeProgressEntity> = emptyList(),
    @SerializedName("media_cache") val mediaCache: List<MediaEntity> = emptyList(),
    @SerializedName("season_cache") val seasonCache: List<SeasonEntity> = emptyList(),
    @SerializedName("episode_cache") val episodeCache: List<EpisodeEntity> = emptyList()
)

class BackupRepository(
    private val userMediaDao: UserMediaDao,
    private val mediaDao: MediaDao,
    private val seasonEpisodeDao: SeasonEpisodeDao
) {
    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    suspend fun exportDataJson(): String {
        val userMediaWithMedia = userMediaDao.getAllUserMediaWithMediaList()
        val readableLibrary = mutableListOf<ReadableMediaItem>()

        for (umWithMedia in userMediaWithMedia) {
            val um = umWithMedia.userMedia
            val media = umWithMedia.media

            val seasonsList = if (media.mediaType == "SERIES") {
                val dbSeasons = mediaDao.getSeasonsListForMedia(media.id)
                val dbProgress = seasonEpisodeDao.getEpisodeProgressListForUserMedia(um.id)
                    .associateBy { it.episodeId }

                dbSeasons.map { s ->
                    val dbEpisodes = mediaDao.getEpisodesListForSeason(s.id)
                    val readableEpisodes = dbEpisodes.map { ep ->
                        val prog = dbProgress[ep.id]
                        ReadableEpisodeItem(
                            episodeNumber = ep.episodeNumber,
                            name = ep.name,
                            overview = ep.overview,
                            airDate = ep.airDate,
                            watched = prog?.watched ?: false,
                            watchedAt = prog?.watchedAt?.let { formatDate(it) }
                        )
                    }
                    ReadableSeasonItem(
                        seasonNumber = s.seasonNumber,
                        name = s.name,
                        episodes = readableEpisodes
                    )
                }
            } else null

            val readableItem = ReadableMediaItem(
                title = media.title,
                mediaType = media.mediaType,
                year = media.year,
                status = WatchStatus.fromString(um.status).displayName,
                personalRating = um.personalRating,
                notes = um.notes,
                provider = media.provider,
                providerId = media.providerId,
                overview = media.overview,
                posterPath = media.posterPath,
                backdropPath = media.backdropPath,
                rating = media.rating,
                director = media.director,
                cast = media.castSummary,
                runtime = media.runtime,
                dateAdded = formatDate(um.dateAdded),
                dateStarted = um.dateStarted?.let { formatDate(it) },
                dateCompleted = um.dateCompleted?.let { formatDate(it) },
                seasons = seasonsList
            )

            readableLibrary.add(readableItem)
        }

        val backup = ReadableRWatchBackup(
            exportedAt = formatDate(System.currentTimeMillis()),
            totalItems = readableLibrary.size,
            library = readableLibrary
        )

        return gson.toJson(backup)
    }

    suspend fun importDataJson(jsonString: String): Result<Int> = runCatching {
        if (jsonString.isBlank()) {
            throw IllegalArgumentException("JSON string is empty")
        }

        // Try importing readable format (version 2) first if 'library' field is present
        if (jsonString.contains("\"library\"")) {
            val readableBackup = gson.fromJson(jsonString, ReadableRWatchBackup::class.java)
                ?: throw IllegalArgumentException("Failed to parse readable backup JSON")
            return@runCatching importReadableBackup(readableBackup)
        }

        // Otherwise fallback to legacy version 1 backup format
        val legacyBackup = gson.fromJson(jsonString, RWatchBackupData::class.java)
            ?: throw IllegalArgumentException("Failed to parse legacy backup JSON")
        return@runCatching importLegacyBackup(legacyBackup)
    }

    private suspend fun importReadableBackup(backup: ReadableRWatchBackup): Int {
        val now = System.currentTimeMillis()
        var count = 0

        for (item in backup.library) {
            val mediaType = item.mediaType.uppercase()
            val provider = if (item.provider.isBlank()) "tmdb" else item.provider.lowercase()
            val providerId = if (item.providerId > 0) item.providerId else Math.abs(item.title.hashCode().toLong())
            val mediaId = "${provider}_${mediaType.lowercase()}_${providerId}"

            // Save Media entity
            val mediaEntity = MediaEntity(
                id = mediaId,
                provider = provider,
                providerId = providerId,
                mediaType = mediaType,
                title = item.title,
                releaseDate = item.year?.toString(),
                year = item.year,
                overview = item.overview,
                posterPath = item.posterPath,
                backdropPath = item.backdropPath,
                runtime = item.runtime,
                rating = item.rating,
                director = item.director,
                castSummary = item.cast
            )
            mediaDao.insertMedia(mediaEntity)

            // Save UserMedia entity
            val watchStatus = WatchStatus.fromString(item.status)
            val existingUserMedia = userMediaDao.getUserMediaByMediaId(mediaId)
            val userMediaId = existingUserMedia?.id ?: UUID.randomUUID().toString()

            val userMediaEntity = UserMediaEntity(
                id = userMediaId,
                mediaId = mediaId,
                status = watchStatus.name,
                personalRating = item.personalRating,
                notes = item.notes,
                dateAdded = parseTimestamp(item.dateAdded, now),
                dateStarted = parseOptionalTimestamp(
                    item.dateStarted,
                    if (watchStatus == WatchStatus.WATCHING || watchStatus == WatchStatus.WATCHED) now else null
                ),
                dateCompleted = parseOptionalTimestamp(
                    item.dateCompleted,
                    if (watchStatus == WatchStatus.WATCHED) now else null
                ),
                createdAt = existingUserMedia?.createdAt ?: now,
                updatedAt = now
            )
            if (existingUserMedia != null) {
                userMediaDao.updateUserMedia(userMediaEntity)
            } else {
                userMediaDao.insertUserMedia(userMediaEntity)
            }

            // Save Seasons & Episodes if present
            if (!item.seasons.isNullOrEmpty()) {
                for (seasonItem in item.seasons) {
                    val seasonId = "${mediaId}_s${seasonItem.seasonNumber}"
                    val seasonEntity = SeasonEntity(
                        id = seasonId,
                        mediaId = mediaId,
                        providerId = providerId,
                        seasonNumber = seasonItem.seasonNumber,
                        name = seasonItem.name,
                        episodeCount = seasonItem.episodes.size
                    )
                    mediaDao.insertSeasons(listOf(seasonEntity))

                    val episodeEntities = mutableListOf<EpisodeEntity>()
                    val progressEntities = mutableListOf<EpisodeProgressEntity>()

                    for (epItem in seasonItem.episodes) {
                        val epId = "${seasonId}_e${epItem.episodeNumber}"
                        episodeEntities.add(
                            EpisodeEntity(
                                id = epId,
                                seasonId = seasonId,
                                mediaId = mediaId,
                                providerId = providerId,
                                seasonNumber = seasonItem.seasonNumber,
                                episodeNumber = epItem.episodeNumber,
                                name = epItem.name,
                                overview = epItem.overview,
                                airDate = epItem.airDate
                            )
                        )

                        progressEntities.add(
                            EpisodeProgressEntity(
                                id = UUID.randomUUID().toString(),
                                userMediaId = userMediaId,
                                episodeId = epId,
                                watched = epItem.watched,
                                watchedAt = if (epItem.watched) parseTimestamp(epItem.watchedAt, now) else null
                            )
                        )
                    }

                    if (episodeEntities.isNotEmpty()) {
                        mediaDao.insertEpisodes(episodeEntities)
                        seasonEpisodeDao.insertEpisodeProgressList(progressEntities)
                    }
                }
            }

            count++
        }

        return count
    }

    private suspend fun importLegacyBackup(backup: RWatchBackupData): Int {
        if (backup.format != "rwatch") {
            throw IllegalArgumentException("Unrecognized backup format: '${backup.format}' (expected 'rwatch')")
        }

        if (backup.mediaCache.isNotEmpty()) {
            mediaDao.insertMediaList(backup.mediaCache)
        }
        if (backup.seasonCache.isNotEmpty()) {
            mediaDao.insertSeasons(backup.seasonCache)
        }
        if (backup.episodeCache.isNotEmpty()) {
            mediaDao.insertEpisodes(backup.episodeCache)
        }

        var count = 0
        for (um in backup.userMedia) {
            userMediaDao.insertUserMedia(um)
            count++
        }

        if (backup.episodeProgress.isNotEmpty()) {
            seasonEpisodeDao.insertEpisodeProgressList(backup.episodeProgress)
        }

        return count
    }

    private fun formatDate(timestamp: Long): String {
        return try {
            dateFormat.format(Date(timestamp))
        } catch (e: Exception) {
            ""
        }
    }

    private fun parseTimestamp(dateStr: String?, defaultVal: Long): Long {
        if (dateStr.isNullOrBlank()) return defaultVal
        return try {
            dateFormat.parse(dateStr)?.time ?: dateStr.toLongOrNull() ?: defaultVal
        } catch (e: Exception) {
            dateStr.toLongOrNull() ?: defaultVal
        }
    }

    private fun parseOptionalTimestamp(dateStr: String?, defaultVal: Long?): Long? {
        if (dateStr.isNullOrBlank()) return defaultVal
        return try {
            dateFormat.parse(dateStr)?.time ?: dateStr.toLongOrNull() ?: defaultVal
        } catch (e: Exception) {
            dateStr.toLongOrNull() ?: defaultVal
        }
    }
}
