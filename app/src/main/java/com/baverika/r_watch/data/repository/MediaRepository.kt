package com.baverika.r_watch.data.repository

import com.baverika.r_watch.data.local.dao.MediaDao
import com.baverika.r_watch.data.local.dao.SearchHistoryDao
import com.baverika.r_watch.data.local.entity.EpisodeEntity
import com.baverika.r_watch.data.local.entity.GenreEntity
import com.baverika.r_watch.data.local.entity.MediaEntity
import com.baverika.r_watch.data.local.entity.MediaGenreCrossRef
import com.baverika.r_watch.data.local.entity.SearchHistoryEntity
import com.baverika.r_watch.data.local.entity.SeasonEntity
import com.baverika.r_watch.data.model.GenreModel
import com.baverika.r_watch.data.model.MediaItemModel
import com.baverika.r_watch.data.model.SeasonModel
import com.baverika.r_watch.data.model.EpisodeModel
import com.baverika.r_watch.data.remote.MetadataProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MediaRepository(
    private val mediaDao: MediaDao,
    private val searchHistoryDao: SearchHistoryDao,
    private val metadataProvider: MetadataProvider
) {
    suspend fun searchOnline(query: String): Result<List<MediaItemModel>> {
        if (query.trim().isBlank()) return Result.success(emptyList())

        // Save search query to history
        searchHistoryDao.insertQuery(SearchHistoryEntity(query = query.trim()))

        return metadataProvider.searchMedia(query.trim())
    }

    fun getRecentSearches(): Flow<List<String>> {
        return searchHistoryDao.getRecentSearches(10).map { list -> list.map { it.query } }
    }

    suspend fun clearSearchHistory() {
        searchHistoryDao.clearHistory()
    }

    suspend fun getMediaDetails(mediaId: String, forceRefresh: Boolean = false): Result<MediaItemModel> {
        val cachedEntity = mediaDao.getMediaById(mediaId)
        if (cachedEntity != null && !forceRefresh) {
            val seasons = loadCachedSeasons(mediaId)
            val genres = mediaDao.getGenresForMedia(mediaId).map { GenreModel(it.id, it.name) }
            return Result.success(cachedEntity.toDomainModel(seasons, genres))
        }

        val (provider, providerId, type) = parseMediaId(mediaId)
            ?: return Result.failure(IllegalArgumentException("Invalid media ID format: $mediaId"))

        val fetchResult = if (type == "MOVIE") {
            metadataProvider.getMovieDetails(providerId)
        } else {
            metadataProvider.getSeriesDetails(providerId)
        }

        return fetchResult.onSuccess { mediaModel ->
            saveMediaModelToLocal(mediaModel)
            if (mediaModel.mediaType == "SERIES") {
                mediaModel.seasons.forEach { season ->
                    getSeasonDetails(mediaId, season.seasonNumber, forceRefresh = forceRefresh)
                }
            }
        }
    }

    suspend fun getSeasonDetails(mediaId: String, seasonNumber: Int, forceRefresh: Boolean = false): Result<SeasonModel> {
        val (provider, providerId, type) = parseMediaId(mediaId)
            ?: return Result.failure(IllegalArgumentException("Invalid media ID format"))

        if (!forceRefresh) {
            val cachedSeason = mediaDao.getSeasonByNumber(mediaId, seasonNumber)
            if (cachedSeason != null) {
                val cachedEpisodes = mediaDao.getEpisodesListForSeason(cachedSeason.id)
                if (cachedEpisodes.isNotEmpty()) {
                    val episodeModels = cachedEpisodes.map { ep ->
                        EpisodeModel(
                            id = ep.id,
                            seasonId = ep.seasonId,
                            mediaId = ep.mediaId,
                            providerId = ep.providerId,
                            seasonNumber = ep.seasonNumber,
                            episodeNumber = ep.episodeNumber,
                            name = ep.name,
                            overview = ep.overview,
                            airDate = ep.airDate,
                            runtime = ep.runtime
                        )
                    }
                    return Result.success(
                        SeasonModel(
                            id = cachedSeason.id,
                            mediaId = cachedSeason.mediaId,
                            providerId = cachedSeason.providerId,
                            seasonNumber = cachedSeason.seasonNumber,
                            name = cachedSeason.name,
                            overview = cachedSeason.overview,
                            airDate = cachedSeason.airDate,
                            posterPath = cachedSeason.posterPath,
                            episodeCount = cachedSeason.episodeCount,
                            episodes = episodeModels
                        )
                    )
                }
            }
        }

        return metadataProvider.getSeasonDetails(providerId, seasonNumber).onSuccess { seasonModel ->
            saveSeasonModelToLocal(seasonModel)
        }
    }

    /**
     * Requirement #22: Refresh Metadata
     * Updates overview, poster, backdrop, cast, genres, seasons, and episodes.
     * NEVER overwrites user status, personal rating, notes, or episode progress!
     */
    suspend fun refreshMetadata(mediaId: String): Result<MediaItemModel> {
        return getMediaDetails(mediaId, forceRefresh = true)
    }

    suspend fun saveMediaModelToLocal(mediaModel: MediaItemModel) {
        val entity = MediaEntity(
            id = mediaModel.id,
            provider = mediaModel.provider,
            providerId = mediaModel.providerId,
            mediaType = mediaModel.mediaType,
            title = mediaModel.title,
            originalTitle = mediaModel.originalTitle,
            releaseDate = mediaModel.releaseDate,
            year = mediaModel.year,
            overview = mediaModel.overview,
            posterPath = mediaModel.posterPath,
            backdropPath = mediaModel.backdropPath,
            runtime = mediaModel.runtime,
            rating = mediaModel.rating,
            voteCount = mediaModel.voteCount,
            director = mediaModel.director,
            castSummary = mediaModel.castSummary,
            updatedAt = System.currentTimeMillis()
        )
        mediaDao.insertMedia(entity)

        if (mediaModel.genres.isNotEmpty()) {
            val genreEntities = mediaModel.genres.map { GenreEntity(it.id, it.name) }
            val crossRefs = mediaModel.genres.map { MediaGenreCrossRef(mediaModel.id, it.id) }
            mediaDao.insertGenres(genreEntities)
            mediaDao.insertMediaGenreCrossRefs(crossRefs)
        }

        if (mediaModel.seasons.isNotEmpty()) {
            val seasonEntities = mediaModel.seasons.map { s ->
                SeasonEntity(
                    id = s.id,
                    mediaId = mediaModel.id,
                    providerId = s.providerId,
                    seasonNumber = s.seasonNumber,
                    name = s.name,
                    overview = s.overview,
                    airDate = s.airDate,
                    posterPath = s.posterPath,
                    episodeCount = s.episodeCount
                )
            }
            mediaDao.insertSeasons(seasonEntities)
        }
    }

    suspend fun saveSeasonModelToLocal(seasonModel: SeasonModel) {
        val seasonEntity = SeasonEntity(
            id = seasonModel.id,
            mediaId = seasonModel.mediaId,
            providerId = seasonModel.providerId,
            seasonNumber = seasonModel.seasonNumber,
            name = seasonModel.name,
            overview = seasonModel.overview,
            airDate = seasonModel.airDate,
            posterPath = seasonModel.posterPath,
            episodeCount = seasonModel.episodes.size
        )
        mediaDao.insertSeasons(listOf(seasonEntity))

        if (seasonModel.episodes.isNotEmpty()) {
            val episodeEntities = seasonModel.episodes.map { ep ->
                EpisodeEntity(
                    id = ep.id,
                    seasonId = seasonModel.id,
                    mediaId = seasonModel.mediaId,
                    providerId = ep.providerId,
                    seasonNumber = ep.seasonNumber,
                    episodeNumber = ep.episodeNumber,
                    name = ep.name,
                    overview = ep.overview,
                    airDate = ep.airDate,
                    runtime = ep.runtime
                )
            }
            mediaDao.insertEpisodes(episodeEntities)
        }
    }

    private suspend fun loadCachedSeasons(mediaId: String): List<SeasonModel> {
        val seasonEntities = mediaDao.getSeasonsListForMedia(mediaId)
        val allEpisodes = mediaDao.getAllEpisodesForMedia(mediaId)

        return seasonEntities.map { seasonEntity ->
            val seasonEpisodes = allEpisodes
                .filter { it.seasonId == seasonEntity.id }
                .map { ep ->
                    EpisodeModel(
                        id = ep.id,
                        seasonId = ep.seasonId,
                        mediaId = ep.mediaId,
                        providerId = ep.providerId,
                        seasonNumber = ep.seasonNumber,
                        episodeNumber = ep.episodeNumber,
                        name = ep.name,
                        overview = ep.overview,
                        airDate = ep.airDate,
                        runtime = ep.runtime
                    )
                }

            SeasonModel(
                id = seasonEntity.id,
                mediaId = seasonEntity.mediaId,
                providerId = seasonEntity.providerId,
                seasonNumber = seasonEntity.seasonNumber,
                name = seasonEntity.name,
                overview = seasonEntity.overview,
                airDate = seasonEntity.airDate,
                posterPath = seasonEntity.posterPath,
                episodeCount = seasonEntity.episodeCount,
                episodes = seasonEpisodes
            )
        }
    }

    private fun parseMediaId(mediaId: String): Triple<String, Long, String>? {
        val parts = mediaId.split("_")
        if (parts.size != 3) return null
        val provider = parts[0]
        val typeStr = parts[1].uppercase()
        val providerId = parts[2].toLongOrNull() ?: return null
        val type = if (typeStr == "MOVIE") "MOVIE" else "SERIES"
        return Triple(provider, providerId, type)
    }

    private fun MediaEntity.toDomainModel(
        seasons: List<SeasonModel>,
        genres: List<GenreModel> = emptyList()
    ): MediaItemModel {
        return MediaItemModel(
            id = id,
            provider = provider,
            providerId = providerId,
            mediaType = mediaType,
            title = title,
            originalTitle = originalTitle,
            releaseDate = releaseDate,
            year = year,
            overview = overview,
            posterPath = posterPath,
            backdropPath = backdropPath,
            runtime = runtime,
            rating = rating,
            voteCount = voteCount,
            director = director,
            castSummary = castSummary,
            genres = genres,
            seasons = seasons
        )
    }
}
