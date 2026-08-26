package com.baverika.r_watch.data.remote

import com.baverika.r_watch.data.model.MediaItemModel
import com.baverika.r_watch.data.model.SeasonModel

interface MetadataProvider {
    val providerName: String
        get() = "tmdb"

    suspend fun searchMedia(query: String): Result<List<MediaItemModel>>
    suspend fun getMovieDetails(providerId: Long): Result<MediaItemModel>
    suspend fun getSeriesDetails(providerId: Long): Result<MediaItemModel>
    suspend fun getSeasonDetails(providerId: Long, seasonNumber: Int): Result<SeasonModel>
}
