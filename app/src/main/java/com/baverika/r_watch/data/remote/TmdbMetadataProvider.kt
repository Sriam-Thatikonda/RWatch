package com.baverika.r_watch.data.remote

import com.baverika.r_watch.data.config.AppConfig
import com.baverika.r_watch.data.model.GenreModel
import com.baverika.r_watch.data.model.MediaItemModel
import com.baverika.r_watch.data.model.SeasonModel
import com.baverika.r_watch.data.model.EpisodeModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class TmdbMetadataProvider(
    private val apiService: TmdbApiService? = null
) : MetadataProvider {

    override val providerName: String = "tmdb"

    private val service: TmdbApiService by lazy {
        apiService ?: createDefaultService()
    }

    private fun createDefaultService(): TmdbApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }

    private fun getApiKey(): String {
        val apiKey = AppConfig.getTmdbApiKey()
        if (apiKey.isBlank()) {
            throw IllegalStateException("TMDB API key is not configured. Please add your key in Settings.")
        }
        return apiKey
    }

    private fun formatPosterUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http")) return path
        return "https://image.tmdb.org/t/p/w500$path"
    }

    private fun formatBackdropUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http")) return path
        return "https://image.tmdb.org/t/p/w1280$path"
    }

    private fun extractYear(dateString: String?): Int? {
        if (dateString.isNullOrBlank() || dateString.length < 4) return null
        return dateString.substring(0, 4).toIntOrNull()
    }

    override suspend fun searchMedia(query: String): Result<List<MediaItemModel>> = runCatching {
        val apiKey = getApiKey()
        val response = service.searchMulti(apiKey = apiKey, query = query.trim())
        val results = response.results ?: emptyList()

        results.mapNotNull { dto ->
            val type = when (dto.mediaType?.lowercase()) {
                "movie" -> "MOVIE"
                "tv" -> "SERIES"
                else -> return@mapNotNull null
            }

            val title = if (type == "MOVIE") dto.title ?: dto.originalTitle ?: "Untitled"
                        else dto.name ?: dto.originalName ?: "Untitled"
            val releaseDate = if (type == "MOVIE") dto.releaseDate else dto.firstAirDate

            MediaItemModel(
                id = "tmdb_${type.lowercase()}_${dto.id}",
                provider = providerName,
                providerId = dto.id,
                mediaType = type,
                title = title,
                originalTitle = if (type == "MOVIE") dto.originalTitle else dto.originalName,
                releaseDate = releaseDate,
                year = extractYear(releaseDate),
                overview = dto.overview,
                posterPath = formatPosterUrl(dto.posterPath),
                backdropPath = formatBackdropUrl(dto.backdropPath),
                rating = dto.voteAverage,
                voteCount = dto.voteCount
            )
        }
    }

    override suspend fun getMovieDetails(providerId: Long): Result<MediaItemModel> = runCatching {
        val apiKey = getApiKey()
        val dto = service.getMovieDetails(movieId = providerId, apiKey = apiKey)

        val director = dto.credits?.crew?.firstOrNull { it.job.equals("Director", ignoreCase = true) }?.name
        val castList = dto.credits?.cast?.take(5)?.map { it.name }?.joinToString(", ")

        MediaItemModel(
            id = "tmdb_movie_$providerId",
            provider = providerName,
            providerId = providerId,
            mediaType = "MOVIE",
            title = dto.title ?: dto.originalTitle ?: "Untitled Movie",
            originalTitle = dto.originalTitle,
            releaseDate = dto.releaseDate,
            year = extractYear(dto.releaseDate),
            overview = dto.overview,
            posterPath = formatPosterUrl(dto.posterPath),
            backdropPath = formatBackdropUrl(dto.backdropPath),
            runtime = dto.runtime,
            rating = dto.voteAverage,
            voteCount = dto.voteCount,
            director = director,
            castSummary = castList,
            genres = dto.genres?.map { GenreModel(it.id, it.name) } ?: emptyList()
        )
    }

    override suspend fun getSeriesDetails(providerId: Long): Result<MediaItemModel> = runCatching {
        val apiKey = getApiKey()
        val dto = service.getSeriesDetails(seriesId = providerId, apiKey = apiKey)

        val castList = dto.credits?.cast?.take(5)?.map { it.name }?.joinToString(", ")
        val mediaId = "tmdb_series_$providerId"

        val seasonModels = dto.seasons?.map { s ->
            SeasonModel(
                id = "${mediaId}_s${s.seasonNumber}",
                mediaId = mediaId,
                providerId = s.id,
                seasonNumber = s.seasonNumber,
                name = s.name ?: "Season ${s.seasonNumber}",
                overview = s.overview,
                airDate = s.airDate,
                posterPath = formatPosterUrl(s.posterPath),
                episodeCount = s.episodeCount ?: 0
            )
        } ?: emptyList()

        val avgRuntime = dto.episodeRunTime?.average()?.toInt()

        MediaItemModel(
            id = mediaId,
            provider = providerName,
            providerId = providerId,
            mediaType = "SERIES",
            title = dto.name ?: dto.originalName ?: "Untitled Series",
            originalTitle = dto.originalName,
            releaseDate = dto.firstAirDate,
            year = extractYear(dto.firstAirDate),
            overview = dto.overview,
            posterPath = formatPosterUrl(dto.posterPath),
            backdropPath = formatBackdropUrl(dto.backdropPath),
            runtime = avgRuntime,
            rating = dto.voteAverage,
            voteCount = dto.voteCount,
            castSummary = castList,
            genres = dto.genres?.map { GenreModel(it.id, it.name) } ?: emptyList(),
            seasons = seasonModels
        )
    }

    override suspend fun getSeasonDetails(providerId: Long, seasonNumber: Int): Result<SeasonModel> = runCatching {
        val apiKey = getApiKey()
        val dto = service.getSeasonDetails(seriesId = providerId, seasonNumber = seasonNumber, apiKey = apiKey)
        val mediaId = "tmdb_series_$providerId"
        val seasonId = "${mediaId}_s${seasonNumber}"

        val episodes = dto.episodes?.map { ep ->
            EpisodeModel(
                id = "${seasonId}_e${ep.episodeNumber}",
                seasonId = seasonId,
                mediaId = mediaId,
                providerId = ep.id,
                seasonNumber = ep.seasonNumber,
                episodeNumber = ep.episodeNumber,
                name = ep.name ?: "Episode ${ep.episodeNumber}",
                overview = ep.overview,
                airDate = ep.airDate,
                runtime = ep.runtime
            )
        } ?: emptyList()

        SeasonModel(
            id = seasonId,
            mediaId = mediaId,
            providerId = dto.id ?: 0L,
            seasonNumber = dto.seasonNumber,
            name = dto.name ?: "Season $seasonNumber",
            overview = dto.overview,
            airDate = dto.airDate,
            posterPath = formatPosterUrl(dto.posterPath),
            episodeCount = episodes.size,
            episodes = episodes
        )
    }
}
