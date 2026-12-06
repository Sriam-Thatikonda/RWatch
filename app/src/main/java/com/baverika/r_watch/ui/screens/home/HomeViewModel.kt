package com.baverika.r_watch.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.data.repository.EpisodeRepository
import com.baverika.r_watch.data.repository.SeriesProgressSummary
import com.baverika.r_watch.data.repository.UserMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ContinueWatchingItem(
    val userMediaWithMedia: UserMediaWithMedia,
    val progressSummary: SeriesProgressSummary
)

data class HomeUiState(
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val currentlyWatching: List<UserMediaWithMedia> = emptyList(),
    val seriesProgressMap: Map<String, Int> = emptyMap(),
    val recentlyWatched: List<UserMediaWithMedia> = emptyList(),
    val planToWatch: List<UserMediaWithMedia> = emptyList(),
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val userMediaRepository: UserMediaRepository,
    private val episodeRepository: EpisodeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeHomeData()
    }

    private fun observeHomeData() {
        viewModelScope.launch {
            combine(
                userMediaRepository.getAllUserMedia(),
                episodeRepository.observeWatchedEpisodesCount()
            ) { allMedia, _ ->
                allMedia
            }.collect { allMedia ->
                val currentlyWatching = allMedia.filter {
                    WatchStatus.fromString(it.userMedia.status) == WatchStatus.WATCHING
                }

                val planToWatch = allMedia.filter {
                    WatchStatus.fromString(it.userMedia.status) == WatchStatus.PLAN_TO_WATCH
                }

                val recentlyWatched = allMedia
                    .filter { it.userMedia.dateCompleted != null || WatchStatus.fromString(it.userMedia.status) == WatchStatus.WATCHED }
                    .sortedByDescending { it.userMedia.dateCompleted ?: it.userMedia.updatedAt }
                    .take(5)

                val continueWatchingList = mutableListOf<ContinueWatchingItem>()
                val progressMap = mutableMapOf<String, Int>()
                for (item in currentlyWatching) {
                    if (item.media.mediaType == "SERIES") {
                        val progress = episodeRepository.getSeriesProgress(item.userMedia.id, item.media.id)
                        progressMap[item.media.id] = progress.percentageComplete
                        if (progress.nextEpisode != null || progress.watchedEpisodes > 0) {
                            continueWatchingList.add(ContinueWatchingItem(item, progress))
                        }
                    }
                }

                _uiState.value = HomeUiState(
                    continueWatching = continueWatchingList,
                    currentlyWatching = currentlyWatching,
                    seriesProgressMap = progressMap,
                    recentlyWatched = recentlyWatched,
                    planToWatch = planToWatch,
                    isLoading = false
                )
            }
        }
    }

    fun markNextEpisodeWatched(item: ContinueWatchingItem) {
        val nextEp = item.progressSummary.nextEpisode ?: return
        viewModelScope.launch {
            episodeRepository.toggleEpisodeWatched(
                userMediaId = item.userMediaWithMedia.userMedia.id,
                episodeId = nextEp.id,
                watched = true
            )
        }
    }

    class Factory(
        private val userMediaRepository: UserMediaRepository,
        private val episodeRepository: EpisodeRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(userMediaRepository, episodeRepository) as T
        }
    }
}
