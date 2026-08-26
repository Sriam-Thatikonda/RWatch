package com.baverika.r_watch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "episode",
    foreignKeys = [
        ForeignKey(
            entity = SeasonEntity::class,
            parentColumns = ["id"],
            childColumns = ["season_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MediaEntity::class,
            parentColumns = ["id"],
            childColumns = ["media_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("season_id"),
        Index("media_id"),
        Index(value = ["media_id", "season_number", "episode_number"], unique = true)
    ]
)
data class EpisodeEntity(
    @PrimaryKey
    val id: String, // e.g. "tmdb_tv_1399_s1_e1"
    @ColumnInfo(name = "season_id")
    val seasonId: String,
    @ColumnInfo(name = "media_id")
    val mediaId: String,
    @ColumnInfo(name = "provider_id")
    val providerId: Long,
    @ColumnInfo(name = "season_number")
    val seasonNumber: Int,
    @ColumnInfo(name = "episode_number")
    val episodeNumber: Int,
    val name: String,
    val overview: String? = null,
    @ColumnInfo(name = "air_date")
    val airDate: String? = null,
    val runtime: Int? = null
)
