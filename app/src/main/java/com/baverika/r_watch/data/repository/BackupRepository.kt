package com.baverika.r_watch.data.repository

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.SeasonEntity
import com.baverika.r_watch.data.local.entity.UserMediaEntity
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName

data class RWatchBackupData(
    @SerializedName("format") val format: String = "rwatch",
    @SerializedName("version") val version: Int = 1,
    @SerializedName("exported_at") val exportedAt: Long = System.currentTimeMillis(),
    @SerializedName("user_media") val userMedia: List<UserMediaEntity>,
    @SerializedName("episode_progress") val episodeProgress: List<EpisodeProgressEntity>,
    @SerializedName("media_cache") val mediaCache: List<MediaEntity>,
    @SerializedName("season_cache") val seasonCache: List<SeasonEntity>,
    @SerializedName("episode_cache") val episodeCache: List<EpisodeEntity>
)

class BackupRepository(
    private val userMediaDao: UserMediaDao,
    private val mediaDao: MediaDao,
    private val seasonEpisodeDao: SeasonEpisodeDao
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun exportDataJson(): String {
        val userMediaWithMedia = userMediaDao.getAllUserMediaWithMediaList()
        val userMediaList = userMediaWithMedia.map { it.userMedia }
        val mediaList = userMediaWithMedia.map { it.media }

        val allProgress = mutableListOf<EpisodeProgressEntity>()
        val allSeasons = mutableListOf<SeasonEntity>()
        val allEpisodes = mutableListOf<EpisodeEntity>()

        for (um in userMediaList) {
            val progress = seasonEpisodeDao.getEpisodeProgressListForUserMedia(um.id)
            allProgress.addAll(progress)

            val seasons = mediaDao.getSeasonsListForMedia(um.mediaId)
            allSeasons.addAll(seasons)

            val episodes = mediaDao.getAllEpisodesForMedia(um.mediaId)
            allEpisodes.addAll(episodes)
        }

        val backup = RWatchBackupData(
            userMedia = userMediaList,
            episodeProgress = allProgress,
            mediaCache = mediaList.distinctBy { it.id },
            seasonCache = allSeasons.distinctBy { it.id },
            episodeCache = allEpisodes.distinctBy { it.id }
        )

        return gson.toJson(backup)
    }

    suspend fun importDataJson(jsonString: String): Result<Int> = runCatching {
        val backup = gson.fromJson(jsonString, RWatchBackupData::class.java)
            ?: throw IllegalArgumentException("Invalid or empty JSON file")

        if (backup.format != "rwatch") {
            throw IllegalArgumentException("Unrecognized backup format: '${backup.format}' (expected 'rwatch')")
        }

        if (backup.version > 1) {
            throw IllegalArgumentException("Backup version ${backup.version} is not supported by this version of R-Watch.")
        }

        // Restore media cache
        if (backup.mediaCache.isNotEmpty()) {
            mediaDao.insertMediaList(backup.mediaCache)
        }
        if (backup.seasonCache.isNotEmpty()) {
            mediaDao.insertSeasons(backup.seasonCache)
        }
        if (backup.episodeCache.isNotEmpty()) {
            mediaDao.insertEpisodes(backup.episodeCache)
        }

        // Restore user media & progress
        var count = 0
        for (um in backup.userMedia) {
            userMediaDao.insertUserMedia(um)
            count++
        }

        if (backup.episodeProgress.isNotEmpty()) {
            seasonEpisodeDao.insertEpisodeProgressList(backup.episodeProgress)
        }

        count
    }
}
