package com.baverika.r_watch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "season",
    foreignKeys = [
        ForeignKey(
            entity = MediaEntity::class,
            parentColumns = ["id"],
            childColumns = ["media_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("media_id"),
        Index(value = ["media_id", "season_number"], unique = true)
    ]
)
data class SeasonEntity(
    @PrimaryKey
    val id: String, // e.g. "tmdb_tv_1399_s1"
    @ColumnInfo(name = "media_id")
    val mediaId: String,
    @ColumnInfo(name = "provider_id")
    val providerId: Long,
    @ColumnInfo(name = "season_number")
    val seasonNumber: Int,
    val name: String,
    val overview: String? = null,
    @ColumnInfo(name = "air_date")
    val airDate: String? = null,
    @ColumnInfo(name = "poster_path")
    val posterPath: String? = null,
    @ColumnInfo(name = "episode_count")
    val episodeCount: Int = 0
)
