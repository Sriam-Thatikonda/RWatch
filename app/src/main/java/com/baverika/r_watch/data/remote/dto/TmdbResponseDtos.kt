package com.baverika.r_watch.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbMultiSearchResponse(
    val page: Int? = null,
    val results: List<TmdbSearchResultDto>? = null,
    @SerializedName("total_results") val totalResults: Int? = null
)

data class TmdbSearchResultDto(
    val id: Long,
    @SerializedName("media_type") val mediaType: String? = null, // "movie", "tv", "person"
    val title: String? = null, // for movie
    val name: String? = null, // for tv
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Float? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    @SerializedName("genre_ids") val genreIds: List<Int>? = null
)

data class TmdbMovieDetailsDto(
    val id: Long,
    val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    val runtime: Int? = null,
    @SerializedName("vote_average") val voteAverage: Float? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    val genres: List<TmdbGenreDto>? = null,
    val credits: TmdbCreditsDto? = null
)

data class TmdbSeriesDetailsDto(
    val id: Long,
    val name: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("last_air_date") val lastAirDate: String? = null,
    @SerializedName("number_of_seasons") val numberOfSeasons: Int? = null,
    @SerializedName("number_of_episodes") val numberOfEpisodes: Int? = null,
    @SerializedName("episode_run_time") val episodeRunTime: List<Int>? = null,
    @SerializedName("vote_average") val voteAverage: Float? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    val genres: List<TmdbGenreDto>? = null,
    val seasons: List<TmdbSeasonInfoDto>? = null,
    val credits: TmdbCreditsDto? = null
)

data class TmdbSeasonInfoDto(
    val id: Long,
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("episode_count") val episodeCount: Int? = null
)

data class TmdbSeasonDetailsDto(
    val id: Long? = null,
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    val episodes: List<TmdbEpisodeDto>? = null
)

data class TmdbEpisodeDto(
    val id: Long,
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    val runtime: Int? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Float? = null
)

data class TmdbGenreDto(
    val id: Int,
    val name: String
)

data class TmdbCreditsDto(
    val cast: List<TmdbCastDto>? = null,
    val crew: List<TmdbCrewDto>? = null
)

data class TmdbCastDto(
    val id: Long,
    val name: String,
    val character: String? = null
)

data class TmdbCrewDto(
    val id: Long,
    val name: String,
    val job: String? = null
)
