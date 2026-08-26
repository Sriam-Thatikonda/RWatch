package com.baverika.r_watch.data.model

data class MediaItemModel(
    val id: String, // e.g. "tmdb_movie_157336" or "tmdb_tv_1399"
    val provider: String = "tmdb",
    val providerId: Long,
    val mediaType: String, // "MOVIE" or "SERIES"
    val title: String,
    val originalTitle: String? = null,
    val releaseDate: String? = null,
    val year: Int? = null,
    val overview: String? = null,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val runtime: Int? = null, // minutes
    val rating: Float? = null, // TMDB rating 0-10
    val voteCount: Int? = null,
    val director: String? = null,
    val castSummary: String? = null,
    val genres: List<GenreModel> = emptyList(),
    val seasons: List<SeasonModel> = emptyList()
)

data class GenreModel(
    val id: Int,
    val name: String
)

data class SeasonModel(
    val id: String,
    val mediaId: String,
    val providerId: Long,
    val seasonNumber: Int,
    val name: String,
    val overview: String? = null,
    val airDate: String? = null,
    val posterPath: String? = null,
    val episodeCount: Int = 0,
    val episodes: List<EpisodeModel> = emptyList()
)

data class EpisodeModel(
    val id: String,
    val seasonId: String,
    val mediaId: String,
    val providerId: Long,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val name: String,
    val overview: String? = null,
    val airDate: String? = null,
    val runtime: Int? = null
)
