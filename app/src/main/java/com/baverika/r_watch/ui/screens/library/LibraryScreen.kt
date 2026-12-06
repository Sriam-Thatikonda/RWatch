package com.baverika.r_watch.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.ui.components.MediaPosterCard
import com.baverika.r_watch.ui.components.PosterFallbackUI
import com.baverika.r_watch.ui.components.StatusBadge
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.SurfaceCard
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.SurfaceDark
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextPrimary
import com.baverika.r_watch.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onNavigateToMediaDetails: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Top Header & Local Search Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Library",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { isSortMenuExpanded = true }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort", tint = PrimaryGold)
                        }

                        DropdownMenu(
                            expanded = isSortMenuExpanded,
                            onDismissRequest = { isSortMenuExpanded = false },
                            modifier = Modifier.background(SurfaceDark)
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            color = if (uiState.sortOption == option) PrimaryGold else TextPrimary,
                                            fontWeight = if (uiState.sortOption == option) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSortOption(option)
                                        isSortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(onClick = { viewModel.toggleViewMode() }) {
                        Icon(
                            imageVector = if (uiState.isGridView) Icons.AutoMirrored.Filled.List else Icons.Default.GridView,
                            contentDescription = "Toggle View Mode",
                            tint = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search your library...", color = TextMuted) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGold,
                    unfocusedBorderColor = SurfaceCardBorder,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )
        }

        // 1. Media Type Tabs (All / Movies / Series)
        TabRow(
            selectedTabIndex = uiState.mediaFilter.ordinal,
            containerColor = SurfaceDark,
            contentColor = PrimaryGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.mediaFilter.ordinal]),
                    color = PrimaryGold
                )
            }
        ) {
            MediaTypeFilter.entries.forEach { filter ->
                Tab(
                    selected = uiState.mediaFilter == filter,
                    onClick = { viewModel.setMediaTypeFilter(filter) },
                    text = {
                        Text(
                            text = filter.label,
                            fontWeight = if (uiState.mediaFilter == filter) FontWeight.Bold else FontWeight.Normal,
                            color = if (uiState.mediaFilter == filter) PrimaryGold else TextSecondary
                        )
                    }
                )
            }
        }

        // 2. Watch Status Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.statusFilter == null,
                    onClick = { viewModel.setStatusFilter(null) },
                    label = { Text("All Statuses") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryGold,
                        selectedLabelColor = Color.Black,
                        containerColor = SurfaceCard,
                        labelColor = TextSecondary
                    )
                )
            }
            items(WatchStatus.entries.toTypedArray()) { status ->
                FilterChip(
                    selected = uiState.statusFilter == status,
                    onClick = { viewModel.setStatusFilter(status) },
                    label = { Text(status.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryGold,
                        selectedLabelColor = Color.Black,
                        containerColor = SurfaceCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        // Library Items Count & Active Sort Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val countLabel = if (uiState.items.size == 1) "1 item" else "${uiState.items.size} items"
            Text(
                text = "Showing $countLabel",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            Text(
                text = "Sorted by ${uiState.sortOption.label}",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
        }

        if (uiState.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (uiState.rawCount == 0) Icons.Default.Movie else Icons.Default.FilterListOff,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (uiState.rawCount == 0) "No titles added to R-Watch yet." else "No matching items found.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                    )
                    if (uiState.rawCount > 0) {
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { viewModel.clearFilters() },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SurfaceCardBorder)
                        ) {
                            Text("Clear Filters", color = PrimaryGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (uiState.isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.items, key = { it.userMedia.id }) { item ->
                    MediaPosterCard(
                        title = item.media.title,
                        posterPath = item.media.posterPath,
                        mediaType = item.media.mediaType,
                        year = item.media.year,
                        rating = item.userMedia.personalRating ?: item.media.rating,
                        status = WatchStatus.fromString(item.userMedia.status),
                        onClick = { onNavigateToMediaDetails(item.media.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.items, key = { it.userMedia.id }) { item ->
                    LibraryListItem(
                        item = item,
                        onClick = { onNavigateToMediaDetails(item.media.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun LibraryListItem(
    item: UserMediaWithMedia,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceCard)
            .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(SurfaceDark)
        ) {
            if (!item.media.posterPath.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = item.media.posterPath,
                    contentDescription = item.media.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = { PosterFallbackUI(title = item.media.title, mediaType = item.media.mediaType) }
                )
            } else {
                PosterFallbackUI(title = item.media.title, mediaType = item.media.mediaType)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.media.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (item.media.mediaType == "MOVIE") "Movie" else "TV Series",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                if (item.media.year != null) {
                    Text(
                        text = " · ${item.media.year}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                val displayRating = item.userMedia.personalRating ?: item.media.rating
                if (displayRating != null && displayRating > 0f) {
                    Text(
                        text = " · ",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PrimaryGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", displayRating),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PrimaryGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        StatusBadge(status = WatchStatus.fromString(item.userMedia.status))
    }
}
