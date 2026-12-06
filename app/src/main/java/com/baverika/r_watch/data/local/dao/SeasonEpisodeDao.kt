package com.baverika.r_watch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.EpisodeProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SeasonEpisodeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodeProgress(progress: EpisodeProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodeProgressList(progressList: List<EpisodeProgressEntity>)

    @Query("SELECT * FROM episode_progress WHERE user_media_id = :userMediaId")
    fun getEpisodeProgressForUserMedia(userMediaId: String): Flow<List<EpisodeProgressEntity>>

    @Query("SELECT * FROM episode_progress WHERE user_media_id = :userMediaId")
    suspend fun getEpisodeProgressListForUserMedia(userMediaId: String): List<EpisodeProgressEntity>

    @Query("SELECT * FROM episode_progress WHERE user_media_id = :userMediaId AND episode_id = :episodeId")
    suspend fun getProgressForEpisode(userMediaId: String, episodeId: String): EpisodeProgressEntity?

    @Query("UPDATE episode_progress SET watched = :watched, watched_at = :watchedAt WHERE user_media_id = :userMediaId AND episode_id = :episodeId")
    suspend fun updateEpisodeProgress(userMediaId: String, episodeId: String, watched: Boolean, watchedAt: Long?)

    @Query("""
        UPDATE episode_progress
        SET watched = :watched, watched_at = :watchedAt
        WHERE user_media_id = :userMediaId AND episode_id IN (
            SELECT id FROM episode WHERE season_id = :seasonId
        )
    """)
    suspend fun updateSeasonProgress(userMediaId: String, seasonId: String, watched: Boolean, watchedAt: Long?)

    @Query("SELECT COUNT(*) FROM episode_progress WHERE user_media_id = :userMediaId AND watched = 1")
    fun getWatchedEpisodeCount(userMediaId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM episode_progress WHERE user_media_id = :userMediaId AND watched = 1")
    suspend fun getWatchedEpisodeCountSync(userMediaId: String): Int

    @Query("SELECT COUNT(*) FROM episode_progress WHERE watched = 1")
    suspend fun getTotalWatchedEpisodesAllTime(): Int

    @Query("SELECT COUNT(*) FROM episode_progress WHERE watched = 1")
    fun observeTotalWatchedEpisodes(): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(COALESCE(e.runtime, m.runtime, 45)), 0)
        FROM episode_progress ep
        INNER JOIN episode e ON ep.episode_id = e.id
        INNER JOIN media m ON e.media_id = m.id
        WHERE ep.watched = 1
    """)
    suspend fun getTotalWatchedEpisodeMinutes(): Long

    @Query("SELECT COUNT(*) FROM episode_progress WHERE watched = 1 AND watched_at >= :startTime")
    suspend fun getWatchedEpisodesSince(startTime: Long): Int

    @Query("""
        SELECT ep.* FROM episode_progress ep
        INNER JOIN episode e ON ep.episode_id = e.id
        WHERE ep.user_media_id = :userMediaId AND ep.watched = 1 AND ep.watched_at IS NOT NULL
        ORDER BY ep.watched_at DESC
        LIMIT 1
    """)
    suspend fun getMostRecentlyWatchedEpisodeProgress(userMediaId: String): EpisodeProgressEntity?
}
