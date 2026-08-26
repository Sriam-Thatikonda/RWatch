package com.baverika.r_watch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media",
    indices = [
        Index(value = ["provider", "provider_id", "media_type"], unique = true)
    ]
)
data class MediaEntity(
    @PrimaryKey
    val id: String, // e.g. "tmdb_movie_157336" or "tmdb_tv_1399"
    val provider: String = "tmdb",
    @ColumnInfo(name = "provider_id")
    val providerId: Long,
    @ColumnInfo(name = "media_type")
    val mediaType: String, // "MOVIE" or "SERIES"
    val title: String,
    @ColumnInfo(name = "original_title")
    val originalTitle: String? = null,
    @ColumnInfo(name = "release_date")
    val releaseDate: String? = null,
    val year: Int? = null,
    val overview: String? = null,
    @ColumnInfo(name = "poster_path")
    val posterPath: String? = null,
    @ColumnInfo(name = "backdrop_path")
    val backdropPath: String? = null,
    val runtime: Int? = null, // in minutes
    val rating: Float? = null, // TMDB rating 0-10
    @ColumnInfo(name = "vote_count")
    val voteCount: Int? = null,
    val director: String? = null,
    @ColumnInfo(name = "cast_summary")
    val castSummary: String? = null,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
