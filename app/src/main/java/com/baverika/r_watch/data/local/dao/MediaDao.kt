package com.baverika.r_watch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.GenreEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.MediaGenreCrossRef
import com.baverika.r_watch.data.local.entity.SeasonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaList(mediaList: List<MediaEntity>)

    @Query("SELECT * FROM media WHERE id = :id")
    suspend fun getMediaById(id: String): MediaEntity?

    @Query("SELECT * FROM media WHERE provider = :provider AND provider_id = :providerId AND media_type = :mediaType")
    suspend fun getMediaByProviderId(provider: String, providerId: Long, mediaType: String): MediaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenres(genres: List<GenreEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaGenreCrossRefs(refs: List<MediaGenreCrossRef>)

    @Query("""
        SELECT g.* FROM genre g
        INNER JOIN media_genre_cross_ref ref ON g.id = ref.genre_id
        WHERE ref.media_id = :mediaId
        ORDER BY g.name ASC
    """)
    suspend fun getGenresForMedia(mediaId: String): List<GenreEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeasons(seasons: List<SeasonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Query("SELECT * FROM season WHERE media_id = :mediaId ORDER BY season_number ASC")
    fun getSeasonsForMedia(mediaId: String): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM season WHERE media_id = :mediaId ORDER BY season_number ASC")
    suspend fun getSeasonsListForMedia(mediaId: String): List<SeasonEntity>

    @Query("SELECT * FROM episode WHERE season_id = :seasonId ORDER BY episode_number ASC")
    fun getEpisodesForSeason(seasonId: String): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episode WHERE media_id = :mediaId ORDER BY season_number ASC, episode_number ASC")
    suspend fun getAllEpisodesForMedia(mediaId: String): List<EpisodeEntity>

    @Query("SELECT * FROM season WHERE media_id = :mediaId AND season_number = :seasonNumber LIMIT 1")
    suspend fun getSeasonByNumber(mediaId: String, seasonNumber: Int): SeasonEntity?

    @Query("SELECT * FROM episode WHERE season_id = :seasonId ORDER BY episode_number ASC")
    suspend fun getEpisodesListForSeason(seasonId: String): List<EpisodeEntity>

    @Query("DELETE FROM media WHERE id NOT IN (SELECT media_id FROM user_media)")
    suspend fun clearUnusedMediaCache()
}
