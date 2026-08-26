package com.baverika.r_watch.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "genre")
data class GenreEntity(
    @PrimaryKey
    val id: Int,
    val name: String
)

@Entity(
    tableName = "media_genre_cross_ref",
    primaryKeys = ["media_id", "genre_id"],
    indices = [Index("genre_id")]
)
data class MediaGenreCrossRef(
    val media_id: String,
    val genre_id: Int
)
