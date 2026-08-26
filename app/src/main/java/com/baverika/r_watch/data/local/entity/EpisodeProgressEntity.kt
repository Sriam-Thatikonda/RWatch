package com.baverika.r_watch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "episode_progress",
    foreignKeys = [
        ForeignKey(
            entity = UserMediaEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_media_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EpisodeEntity::class,
            parentColumns = ["id"],
            childColumns = ["episode_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_media_id", "episode_id"], unique = true),
        Index("episode_id")
    ]
)
data class EpisodeProgressEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "user_media_id")
    val userMediaId: String,
    @ColumnInfo(name = "episode_id")
    val episodeId: String,
    val watched: Boolean = false,
    @ColumnInfo(name = "watched_at")
    val watchedAt: Long? = null
)
