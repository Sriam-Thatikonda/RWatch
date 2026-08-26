package com.baverika.r_watch.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.data.model.MediaItemModel
import com.baverika.r_watch.data.repository.AddToLibraryResult
import com.baverika.r_watch.data.repository.MediaRepository
import com.baverika.r_watch.data.repository.UserMediaRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

data class SearchResultItem(
    val mediaModel: MediaItemModel,
    val isAlreadyInLibrary: Boolean,
    val existingUserMedia: UserMediaWithMedia? = null
)

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResultItem> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val mediaRepository: MediaRepository,
    private val userMediaRepository: UserMediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var searchJob: Job? = null

    init {
        loadRecentSearches()
        observeQueryDebounce()
    }

    private fun loadRecentSearches() {
        viewModelScope.launch {
            mediaRepository.getRecentSearches().collect { searches ->
                _uiState.value = _uiState.value.copy(recentSearches = searches)
            }
        }
    }

    private fun observeQueryDebounce() {
        viewModelScope.launch {
            queryFlow
                .debounce(500L)
                .distinctUntilChanged()
                .collect { text ->
                    if (text.isNotBlank()) {
                        performSearch(text)
                    } else {
                        _uiState.value = _uiState.value.copy(results = emptyList(), isLoading = false, errorMessage = null)
                    }
                }
        }
    }

    fun onQueryChanged(newQuery: String) {
        _uiState.value = _uiState.value.copy(query = newQuery, errorMessage = null)
        queryFlow.value = newQuery
    }

    fun performExplicitSearch() {
        val q = _uiState.value.query.trim()
        if (q.isNotBlank()) {
            performSearch(q)
        }
    }

    private fun performSearch(q: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val result = mediaRepository.searchOnline(q)
            result.onSuccess { items ->
                val searchResults = mutableListOf<SearchResultItem>()
                for (item in items) {
                    val existing = userMediaRepository.findExistingUserMedia(
                        provider = item.provider,
                        providerId = item.providerId,
                        mediaType = item.mediaType
                    )
                    searchResults.add(
                        SearchResultItem(
                            mediaModel = item,
                            isAlreadyInLibrary = existing != null,
                            existingUserMedia = existing
                        )
                    )
                }
                _uiState.value = _uiState.value.copy(
                    results = searchResults,
                    isLoading = false
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    results = emptyList(),
                    isLoading = false,
                    errorMessage = err.message ?: "Unable to reach TMDB. Check your internet connection and try again."
                )
            }
        }
    }

    fun addToLibrary(mediaModel: MediaItemModel, initialStatus: WatchStatus = WatchStatus.PLAN_TO_WATCH, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val addResult = userMediaRepository.addToLibrary(mediaModel, initialStatus)
            when (addResult) {
                is AddToLibraryResult.Success -> {
                    performExplicitSearch() // refresh duplicate states
                    onComplete(addResult.userMediaId)
                }
                is AddToLibraryResult.AlreadyExists -> {
                    onComplete(addResult.existingUserMedia.userMedia.id)
                }
            }
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            mediaRepository.clearSearchHistory()
        }
    }

    class Factory(
        private val mediaRepository: MediaRepository,
        private val userMediaRepository: UserMediaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(mediaRepository, userMediaRepository) as T
        }
    }
}
