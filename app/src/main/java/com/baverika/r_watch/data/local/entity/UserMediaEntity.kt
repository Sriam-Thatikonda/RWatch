package com.baverika.r_watch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class WatchStatus(val displayName: String) {
    PLAN_TO_WATCH("Plan to Watch"),
    WATCHING("Watching"),
    WATCHED("Watched"),
    ON_HOLD("On Hold"),
    DROPPED("Dropped");

    companion object {
        fun fromString(value: String?): WatchStatus {
            if (value.isNullOrBlank()) return PLAN_TO_WATCH
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true)
            } ?: PLAN_TO_WATCH
        }
    }
}

@Entity(
    tableName = "user_media",
    foreignKeys = [
        ForeignKey(
            entity = MediaEntity::class,
            parentColumns = ["id"],
            childColumns = ["media_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["media_id"], unique = true),
        Index("status")
    ]
)
data class UserMediaEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "media_id")
    val mediaId: String,
    val status: String = WatchStatus.PLAN_TO_WATCH.name,
    @ColumnInfo(name = "date_added")
    val dateAdded: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "date_started")
    val dateStarted: Long? = null,
    @ColumnInfo(name = "date_completed")
    val dateCompleted: Long? = null,
    @ColumnInfo(name = "personal_rating")
    val personalRating: Float? = null, // 1.0 - 10.0
    val notes: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
