package com.baverika.r_watch.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.data.repository.UserMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MediaTypeFilter(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    SERIES("Series")
}

enum class SortOption(val label: String) {
    RECENTLY_ADDED("Recently Added"),
    RECENTLY_WATCHED("Recently Watched"),
    TITLE_AZ("Title (A-Z)"),
    RELEASE_YEAR("Release Year"),
    RATING("My Rating")
}

data class LibraryUiState(
    val mediaFilter: MediaTypeFilter = MediaTypeFilter.ALL,
    val statusFilter: WatchStatus? = null, // null means "All"
    val sortOption: SortOption = SortOption.RECENTLY_ADDED,
    val searchQuery: String = "",
    val isGridView: Boolean = true,
    val items: List<UserMediaWithMedia> = emptyList(),
    val rawCount: Int = 0
)

class LibraryViewModel(
    private val userMediaRepository: UserMediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private var allUserMediaList: List<UserMediaWithMedia> = emptyList()

    init {
        observeLibrary()
    }

    private fun observeLibrary() {
        viewModelScope.launch {
            userMediaRepository.getAllUserMedia().collect { list ->
                allUserMediaList = list
                applyFiltersAndSorting()
            }
        }
    }

    fun setMediaTypeFilter(filter: MediaTypeFilter) {
        _uiState.value = _uiState.value.copy(mediaFilter = filter)
        applyFiltersAndSorting()
    }

    fun setStatusFilter(status: WatchStatus?) {
        _uiState.value = _uiState.value.copy(statusFilter = status)
        applyFiltersAndSorting()
    }

    fun setSortOption(sort: SortOption) {
        _uiState.value = _uiState.value.copy(sortOption = sort)
        applyFiltersAndSorting()
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFiltersAndSorting()
    }

    fun toggleViewMode() {
        _uiState.value = _uiState.value.copy(isGridView = !_uiState.value.isGridView)
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            mediaFilter = MediaTypeFilter.ALL,
            statusFilter = null,
            searchQuery = ""
        )
        applyFiltersAndSorting()
    }

    private fun applyFiltersAndSorting() {
        val state = _uiState.value
        var filtered = allUserMediaList

        // 1. Media Type
        if (state.mediaFilter == MediaTypeFilter.MOVIES) {
            filtered = filtered.filter { it.media.mediaType == "MOVIE" }
        } else if (state.mediaFilter == MediaTypeFilter.SERIES) {
            filtered = filtered.filter { it.media.mediaType == "SERIES" }
        }

        // 2. Watch Status
        if (state.statusFilter != null) {
            filtered = filtered.filter {
                WatchStatus.fromString(it.userMedia.status) == state.statusFilter
            }
        }

        // 3. Local Search Query
        if (state.searchQuery.isNotBlank()) {
            val q = state.searchQuery.trim().lowercase()
            filtered = filtered.filter {
                it.media.title.lowercase().contains(q) ||
                it.media.originalTitle?.lowercase()?.contains(q) == true ||
                it.userMedia.notes?.lowercase()?.contains(q) == true
            }
        }

        // 4. Sorting
        val sorted = when (state.sortOption) {
            SortOption.RECENTLY_ADDED -> filtered.sortedByDescending { it.userMedia.dateAdded }
            SortOption.RECENTLY_WATCHED -> filtered.sortedByDescending { it.userMedia.dateCompleted ?: it.userMedia.updatedAt }
            SortOption.TITLE_AZ -> filtered.sortedBy { it.media.title.lowercase() }
            SortOption.RELEASE_YEAR -> filtered.sortedByDescending { it.media.year ?: 0 }
            SortOption.RATING -> filtered.sortedByDescending { it.userMedia.personalRating ?: 0f }
        }

        _uiState.value = state.copy(
            items = sorted,
            rawCount = allUserMediaList.size
        )
    }

    class Factory(
        private val userMediaRepository: UserMediaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(userMediaRepository) as T
        }
    }
}
