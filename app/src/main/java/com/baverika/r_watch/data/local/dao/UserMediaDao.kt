package com.baverika.r_watch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.baverika.r_watch.data.local.entity.UserMediaEntity
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import kotlinx.coroutines.flow.Flow

@Dao
interface UserMediaDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserMedia(userMedia: UserMediaEntity): Long

    @Update
    suspend fun updateUserMedia(userMedia: UserMediaEntity)

    @Query("SELECT * FROM user_media WHERE id = :id")
    suspend fun getUserMediaById(id: String): UserMediaEntity?

    @Query("SELECT * FROM user_media WHERE media_id = :mediaId")
    suspend fun getUserMediaByMediaId(mediaId: String): UserMediaEntity?

    @Transaction
    @Query("SELECT * FROM user_media WHERE media_id = :mediaId")
    suspend fun getUserMediaWithMediaByMediaId(mediaId: String): UserMediaWithMedia?

    @Transaction
    @Query("""
        SELECT um.* FROM user_media um
        INNER JOIN media m ON um.media_id = m.id
        WHERE m.provider = :provider AND m.provider_id = :providerId AND m.media_type = :mediaType
        LIMIT 1
    """)
    suspend fun findExistingUserMedia(provider: String, providerId: Long, mediaType: String): UserMediaWithMedia?

    @Transaction
    @Query("SELECT * FROM user_media ORDER BY updated_at DESC")
    fun getAllUserMediaWithMedia(): Flow<List<UserMediaWithMedia>>

    @Transaction
    @Query("SELECT * FROM user_media ORDER BY updated_at DESC")
    suspend fun getAllUserMediaWithMediaList(): List<UserMediaWithMedia>

    @Transaction
    @Query("SELECT * FROM user_media WHERE status = :status ORDER BY updated_at DESC")
    fun getUserMediaByStatus(status: String): Flow<List<UserMediaWithMedia>>

    @Query("DELETE FROM user_media WHERE id = :userMediaId")
    suspend fun deleteUserMedia(userMediaId: String)

    @Query("DELETE FROM user_media")
    suspend fun deleteAllUserMedia()
}
