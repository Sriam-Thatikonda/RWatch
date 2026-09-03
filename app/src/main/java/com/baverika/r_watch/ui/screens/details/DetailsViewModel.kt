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
        currentMediaId = mediaId
        viewModelScope.launch {
            if (isInitialLoad || _uiState.value.mediaModel == null) {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            }

            val userMedia = userMediaRepository.getUserMediaWithMediaByMediaId(mediaId)
            val mediaResult = mediaRepository.getMediaDetails(mediaId)

            mediaResult.onSuccess { mediaModel ->
                var progress: SeriesProgressSummary? = null
                var seasonModel: SeasonModel? = null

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
                        seasonModel = mediaRepository.getSeasonDetails(mediaId, selectedSeason.seasonNumber).getOrDefault(selectedSeason)
                    }
                }

                _uiState.value = _uiState.value.copy(
                    mediaModel = mediaModel,
                    userMediaWithMedia = userMedia,
                    currentSeasonModel = seasonModel,
                    seriesProgress = progress,
                    selectedSeasonNumber = seasonModel?.seasonNumber ?: _uiState.value.selectedSeasonNumber,
                    isLoading = false
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    userMediaWithMedia = userMedia,
                    isLoading = false,
                    errorMessage = err.message ?: "Failed to load details"
                )
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        val mediaId = currentMediaId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(selectedSeasonNumber = seasonNumber)
            val seasonResult = mediaRepository.getSeasonDetails(mediaId, seasonNumber)
            seasonResult.onSuccess { s ->
                _uiState.value = _uiState.value.copy(currentSeasonModel = s)
            }
        }
    }

    fun addToLibrary(status: WatchStatus = WatchStatus.PLAN_TO_WATCH) {
        val media = _uiState.value.mediaModel ?: return
        viewModelScope.launch {
            userMediaRepository.addToLibrary(media, status)
            currentMediaId?.let { loadDetails(it, isInitialLoad = false) }
        }
    }

    fun updateStatus(status: WatchStatus) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.updateWatchStatus(um.id, status)
            currentMediaId?.let { loadDetails(it, isInitialLoad = false) }
        }
    }

    fun updateRating(rating: Float?) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.updatePersonalRating(um.id, rating)
            currentMediaId?.let { loadDetails(it, isInitialLoad = false) }
        }
    }

    fun updateNotes(notes: String?) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            userMediaRepository.updateNotes(um.id, notes)
            currentMediaId?.let { loadDetails(it, isInitialLoad = false) }
        }
    }

    fun toggleEpisodeWatched(episodeId: String, watched: Boolean) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            episodeRepository.toggleEpisodeWatched(um.id, episodeId, watched)
            currentMediaId?.let { loadDetails(it, isInitialLoad = false) }
        }
    }

    fun toggleSeasonWatched(seasonId: String, watched: Boolean) {
        val um = _uiState.value.userMediaWithMedia?.userMedia ?: return
        viewModelScope.launch {
            episodeRepository.toggleSeasonWatched(um.id, seasonId, watched)
            currentMediaId?.let { loadDetails(it, isInitialLoad = false) }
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
                loadDetails(mediaId)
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
