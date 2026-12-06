package com.baverika.r_watch.data.repository

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SeasonEpisodeDao
import com.baverika.r_watch.data.local.dao.UserMediaDao
import com.baverika.r_watch.data.local.entity.WatchStatus
import java.util.Calendar

data class AppStatistics(
    val moviesWatched: Int,
    val seriesCompleted: Int,
    val currentlyWatching: Int,
    val planToWatch: Int,
    val episodesWatched: Int,
    val moviesWatchedThisYear: Int,
    val seriesCompletedThisYear: Int,
    val episodesWatchedThisYear: Int,
    val totalWatchTimeMinutes: Long,
    val totalWatchTimeHours: Int
)

class StatisticsRepository(
    private val userMediaDao: UserMediaDao,
    private val mediaDao: MediaDao,
    private val seasonEpisodeDao: SeasonEpisodeDao
) {
    suspend fun calculateStatistics(): AppStatistics {
        val allUserMedia = userMediaDao.getAllUserMediaWithMediaList()

        val startOfYear = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var moviesWatched = 0
        var seriesCompleted = 0
        var currentlyWatching = 0
        var planToWatch = 0
        var moviesWatchedThisYear = 0
        var seriesCompletedThisYear = 0
        var totalMovieMinutes: Long = 0

        for (item in allUserMedia) {
            val status = WatchStatus.fromString(item.userMedia.status)
            val isMovie = item.media.mediaType == "MOVIE"

            when (status) {
                WatchStatus.WATCHED -> {
                    if (isMovie) {
                        moviesWatched++
                        val runtime = item.media.runtime ?: 100 // default fallback ~100m
                        totalMovieMinutes += runtime
                        if (item.userMedia.dateCompleted != null && item.userMedia.dateCompleted >= startOfYear) {
                            moviesWatchedThisYear++
                        }
                    } else {
                        seriesCompleted++
                        if (item.userMedia.dateCompleted != null && item.userMedia.dateCompleted >= startOfYear) {
                            seriesCompletedThisYear++
                        }
                    }
                }
                WatchStatus.WATCHING -> currentlyWatching++
                WatchStatus.PLAN_TO_WATCH -> planToWatch++
                else -> {}
            }
        }

        val totalEpisodesWatched = seasonEpisodeDao.getTotalWatchedEpisodesAllTime()
        val episodesWatchedThisYear = seasonEpisodeDao.getWatchedEpisodesSince(startOfYear)

        // Use actual cached episode/series runtime with 45m fallback
        val totalEpisodeMinutes = seasonEpisodeDao.getTotalWatchedEpisodeMinutes()
        val totalMinutes = totalMovieMinutes + totalEpisodeMinutes
        val totalHours = (totalMinutes / 60).toInt()

        return AppStatistics(
            moviesWatched = moviesWatched,
            seriesCompleted = seriesCompleted,
            currentlyWatching = currentlyWatching,
            planToWatch = planToWatch,
            episodesWatched = totalEpisodesWatched,
            moviesWatchedThisYear = moviesWatchedThisYear,
            seriesCompletedThisYear = seriesCompletedThisYear,
            episodesWatchedThisYear = episodesWatchedThisYear,
            totalWatchTimeMinutes = totalMinutes,
            totalWatchTimeHours = totalHours
        )
    }
}
