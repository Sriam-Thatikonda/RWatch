package com.baverika.r_watch.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.data.model.MediaItemModel
import com.baverika.r_watch.data.model.SeasonModel
import com.baverika.r_watch.data.repository.EpisodeRepository
import com.baverika.r_watch.data.repository.MediaRepository
import com.baverika.r_watch.data.repository.SeriesProgressSummary
import com.baverika.r_watch.data.repository.UserMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailsUiState(
    val mediaModel: MediaItemModel? = null,
    val userMediaWithMedia: UserMediaWithMedia? = null,
    val selectedSeasonNumber: Int = 1,
    val currentSeasonModel: SeasonModel? = null,
    val seriesProgress: SeriesProgressSummary? = null,
    val isLoading: Boolean = true,
    val isSeasonLoading: Boolean = false,
    val seasonErrorMessage: String? = null,
    val isRefreshingMetadata: Boolean = false,
    val errorMessage: String? = null,
    val messageToast: String? = null
)

class DetailsViewModel(
    private val mediaRepository: MediaRepository,
    private val userMediaRepository: UserMediaRepository,
    private val episodeRepository: EpisodeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    private var currentMediaId: String? = null

    fun loadDetails(mediaId: String, isInitialLoad: Boolean = true) {
        val isNewMedia = currentMediaId != mediaId
        currentMediaId = mediaId

        viewModelScope.launch {
            if (isNewMedia) {
                _uiState.value = DetailsUiState(isLoading = true)
            }
            fetchAndUpdateDetails(mediaId, showFullLoader = isInitialLoad || isNewMedia || _uiState.value.mediaModel == null)
        }
    }

    private suspend fun fetchAndUpdateDetails(mediaId: String, showFullLoader: Boolean) {
        if (showFullLoader) {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        }

        val userMedia = userMediaRepository.getUserMediaWithMediaByMediaId(mediaId)
        val mediaResult = mediaRepository.getMediaDetails(mediaId)

        mediaResult.onSuccess { mediaModel ->
            var progress: SeriesProgressSummary? = null
            var seasonModel: SeasonModel? = null
            var seasonError: String? = null

            if (mediaModel.mediaType == "SERIES") {
                if (userMedia != null) {
                    progress = episodeRepository.getSeriesProgress(userMedia.userMedia.id, mediaId)
                }
                val targetSeasonNum = if (mediaModel.seasons.any { it.seasonNumber == _uiState.value.selectedSeasonNumber }) {
                    _uiState.value.selectedSeasonNumber
                } else {
                    mediaModel.seasons.firstOrNull { it.seasonNumber == 1 }?.seasonNumber
                        ?: mediaModel.seasons.firstOrNull()?.seasonNumber
                        ?: 1
                }

                val selectedSeason = mediaModel.seasons.firstOrNull { it.seasonNumber == targetSeasonNum }
                if (selectedSeason != null) {
                    val seasonResult = mediaRepository.getSeasonDetails(mediaId, selectedSeason.seasonNumber)
                    seasonResult.onSuccess { loaded ->
                        seasonModel = loaded
                    }.onFailure { err ->
                        seasonModel = selectedSeason.copy(episodes = emptyList())
                        seasonError = err.message ?: "Unable to load episodes for ${selectedSeason.name}."
                    }
                }
            }

            _uiState.value = _uiState.value.copy(
                mediaModel = mediaModel,
                userMediaWithMedia = userMedia,
                currentSeasonModel = seasonModel,
                seriesProgress = progress,
                selectedSeasonNumber = seasonModel?.seasonNumber ?: _uiState.value.selectedSeasonNumber,
                isLoading = false,
                isSeasonLoading = false,
                seasonErrorMessage = seasonError,
                errorMessage = null
            )
        }.onFailure { err ->
            _uiState.value = _uiState.value.copy(
                userMediaWithMedia = userMedia,
                isLoading = false,
                errorMessage = err.message ?: "Failed to load details"
            )
        }
    }

    fun selectSeason(seasonNumber: Int) {
        val mediaId = currentMediaId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedSeasonNumber = seasonNumber,
                isSeasonLoading = true,
                seasonErrorMessage = null
            )
            val seasonResult = mediaRepository.getSeasonDetails(mediaId, seasonNumber)
            seasonResult.onSuccess { s ->
                _uiState.value = _uiState.value.copy(
                    currentSeasonModel = s,
                    isSeasonLoading = false,
                    seasonErrorMessage = null
                )
            }.onFailure { err ->
                val fallbackSeason = _uiState.value.mediaModel?.seasons
                    ?.firstOrNull { it.seasonNumber == seasonNumber }
                    ?.copy(episodes = emptyList())
                _uiState.value = _uiState.value.copy(
                    currentSeasonModel = fallbackSeason,
                    isSeasonLoading = false,
                    seasonErrorMessage = err.message ?: "Unable to load episodes for Season $seasonNumber."
                )
            }
        }
    }

    fun addToLibrary(status: WatchStatus = WatchStatus.PLAN_TO_WATCH) {
        val media = _uiState.value.mediaModel ?: return
        viewModelScope.launch {
            userMediaRepository.addToLibrary(media, status)
            currentMediaId?.let { fetchAndUpdateDetails(it, showFullLoader = false) }
            _uiState.value = _uiState.value.copy(messageToast = "Added to R-Watch")
        }
    }

    fun updateStatus(status: WatchStatus) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.updateWatchStatus(um.id, status)
            currentMediaId?.let { fetchAndUpdateDetails(it, showFullLoader = false) }
        }
    }

    fun updateRating(rating: Float?) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.updatePersonalRating(um.id, rating)
            currentMediaId?.let { fetchAndUpdateDetails(it, showFullLoader = false) }
            _uiState.value = _uiState.value.copy(
                messageToast = if (rating == null) "Rating cleared" else "Rating saved"
            )
        }
    }

    fun updateNotes(notes: String?) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.updateNotes(um.id, notes)
            currentMediaId?.let { fetchAndUpdateDetails(it, showFullLoader = false) }
            _uiState.value = _uiState.value.copy(messageToast = "Notes saved")
        }
    }

    fun toggleEpisodeWatched(episodeId: String, watched: Boolean) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            episodeRepository.toggleEpisodeWatched(um.id, episodeId, watched)
            currentMediaId?.let { fetchAndUpdateDetails(it, showFullLoader = false) }
        }
    }

    fun toggleSeasonWatched(seasonId: String, watched: Boolean) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            episodeRepository.toggleSeasonWatched(um.id, seasonId, watched)
            currentMediaId?.let { fetchAndUpdateDetails(it, showFullLoader = false) }
        }
    }

    /**
     * Requirement #22: Refresh Metadata online
     * NEVER overwrites user rating, notes, status, or watched progress!
     */
    fun refreshMetadata() {
        val mediaId = currentMediaId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshingMetadata = true)
            val result = mediaRepository.refreshMetadata(mediaId)
            result.onSuccess {
                fetchAndUpdateDetails(mediaId, showFullLoader = false)
                _uiState.value = _uiState.value.copy(
                    isRefreshingMetadata = false,
                    messageToast = "Metadata refreshed successfully!"
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isRefreshingMetadata = false,
                    messageToast = "Metadata refresh failed: ${err.message}"
                )
            }
        }
    }

    fun deleteFromLibrary(onComplete: () -> Unit) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.deleteFromLibrary(um.id)
            onComplete()
        }
    }

    fun clearToast() {
        _uiState.value = _uiState.value.copy(messageToast = null)
    }

    class Factory(
        private val mediaRepository: MediaRepository,
        private val userMediaRepository: UserMediaRepository,
        private val episodeRepository: EpisodeRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailsViewModel(mediaRepository, userMediaRepository, episodeRepository) as T
        }
    }
}
