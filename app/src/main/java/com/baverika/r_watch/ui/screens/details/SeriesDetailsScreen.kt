package com.baverika.r_watch.ui.screens.details

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveDone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.model.EpisodeModel
import com.baverika.r_watch.ui.components.PosterFallbackUI
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.StatusWatched
import com.baverika.r_watch.ui.theme.SurfaceCard
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.SurfaceDark
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextPrimary
import com.baverika.r_watch.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeriesDetailsScreen(
    mediaId: String,
    viewModel: DetailsViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(mediaId) {
        viewModel.loadDetails(mediaId)
    }

    LaunchedEffect(uiState.messageToast) {
        uiState.messageToast?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    var showRatingDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUnwatchSeasonDialog by remember { mutableStateOf(false) }
    var isStatusMenuExpanded by remember { mutableStateOf(false) }

    val media = uiState.mediaModel
    val userMedia = uiState.userMediaWithMedia?.userMedia
    val progress = uiState.seriesProgress
    val season = uiState.currentSeasonModel

    if (uiState.isLoading && media == null) {
        DetailsLoadingState(onBackClick = onBackClick)
        return
    }

    if (media == null) {
        DetailsErrorState(
            message = uiState.errorMessage ?: "Series details are unavailable.",
            onRetry = { viewModel.loadDetails(mediaId) },
            onBackClick = onBackClick
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero Backdrop + Overlapping Poster Header
        item(key = "hero_header") {
            Box(modifier = Modifier.fillMaxWidth()) {
                DetailsHeroBackdrop(
                    backdropPath = media.backdropPath,
                    title = media.title,
                    height = 220.dp,
                    isRefreshingMetadata = uiState.isRefreshingMetadata,
                    showDeleteAction = userMedia != null,
                    onBackClick = onBackClick,
                    onRefreshClick = { viewModel.refreshMetadata() },
                    onDeleteClick = { showDeleteDialog = true }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 160.dp, start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(2.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
                            .background(SurfaceCard)
                    ) {
                        if (!media.posterPath.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = media.posterPath,
                                contentDescription = media.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                error = { PosterFallbackUI(title = media.title, mediaType = media.mediaType) }
                            )
                        } else {
                            PosterFallbackUI(title = media.title, mediaType = media.mediaType)
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )

                        val seasonLabel = if (media.seasons.size == 1) "1 Season" else "${media.seasons.size} Seasons"
                        val subtitle = listOfNotNull(
                            seasonLabel.takeIf { media.seasons.isNotEmpty() },
                            media.year?.toString()
                        ).joinToString(" · ")
                        if (subtitle.isNotEmpty()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                            )
                        }

                        if (media.rating != null && media.rating > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = PrimaryGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f TMDB", media.rating),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PrimaryGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Actions, Progress, Genres, Cast, Overview
        item(key = "details_info") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                DetailsLibraryActions(
                    userMedia = userMedia,
                    isStatusMenuExpanded = isStatusMenuExpanded,
                    onStatusMenuExpandedChange = { isStatusMenuExpanded = it },
                    onAddToLibrary = { viewModel.addToLibrary(WatchStatus.PLAN_TO_WATCH) },
                    onSelectStatus = { viewModel.updateStatus(it) },
                    onOpenRatingDialog = { showRatingDialog = true }
                )

                if (progress != null && progress.totalEpisodes > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurfaceCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Overall Progress",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    "${progress.percentageComplete}%",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGold
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LinearProgressIndicator(
                                progress = { progress.percentageComplete / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = PrimaryGold,
                                trackColor = SurfaceDark
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "${progress.watchedEpisodes} / ${progress.totalEpisodes} episodes watched",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                GenreChipsRow(genres = media.genres)

                if (!media.overview.isNullOrBlank()) {
                    Text(
                        text = "Overview",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = media.overview,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    )
                }

                if (!media.castSummary.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Cast", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Text(
                        text = media.castSummary,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }
        }

        // Seasons Tabs
        if (media.seasons.isNotEmpty()) {
            item(key = "seasons_tab_row") {
                val selectedIndex = media.seasons
                    .indexOfFirst { it.seasonNumber == uiState.selectedSeasonNumber }
                    .coerceAtLeast(0)

                ScrollableTabRow(
                    selectedTabIndex = selectedIndex,
                    containerColor = SurfaceDark,
                    contentColor = PrimaryGold,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        if (selectedIndex in tabPositions.indices) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                                color = PrimaryGold
                            )
                        }
                    }
                ) {
                    media.seasons.forEach { s ->
                        Tab(
                            selected = s.seasonNumber == uiState.selectedSeasonNumber,
                            onClick = { viewModel.selectSeason(s.seasonNumber) },
                            text = {
                                Text(
                                    text = s.name,
                                    color = if (s.seasonNumber == uiState.selectedSeasonNumber) PrimaryGold else TextSecondary,
                                    fontWeight = if (s.seasonNumber == uiState.selectedSeasonNumber) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        }

        // Season Loading / Error / Episode List
        if (uiState.isSeasonLoading) {
            item(key = "season_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryGold, modifier = Modifier.size(28.dp))
                }
            }
        } else if (season != null) {
            item(key = "season_actions_bar") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${season.name} (${season.episodes.size} Episodes)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )

                    if (userMedia != null && season.episodes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.toggleSeasonWatched(season.id, true) },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, StatusWatched.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = StatusWatched
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Mark Season Watched",
                                    fontSize = 11.sp,
                                    color = StatusWatched,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { showUnwatchSeasonDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SurfaceCardBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RemoveDone,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = TextMuted
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Unwatch Season", fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            if (season.episodes.isEmpty()) {
                item(key = "season_empty_or_error") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.seasonErrorMessage ?: "No episodes available for ${season.name}.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { viewModel.selectSeason(season.seasonNumber) },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SurfaceCardBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = PrimaryGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry", color = PrimaryGold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                items(season.episodes, key = { ep -> ep.id }) { ep ->
                    val nextEp = progress?.nextEpisode
                    val isNext = nextEp?.id == ep.id
                    val isWatched = progress?.watchedEpisodeIds?.contains(ep.id) == true

                    EpisodeChecklistItem(
                        episode = ep,
                        isWatched = isWatched,
                        isNext = isNext,
                        canToggle = userMedia != null,
                        onToggleWatched = { watched ->
                            viewModel.toggleEpisodeWatched(ep.id, watched)
                        }
                    )
                }
            }
        }

        // Private User Notes Section for Series
        if (userMedia != null) {
            item(key = "series_notes") {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    UserNotesEditor(
                        initialNotes = userMedia.notes ?: "",
                        onSaveNotes = { viewModel.updateNotes(it) }
                    )
                }
            }
        }
    }

    if (showRatingDialog && userMedia != null) {
        RatingDialog(
            currentRating = userMedia.personalRating,
            onDismiss = { showRatingDialog = false },
            onConfirmRating = { newRating ->
                viewModel.updateRating(newRating)
                showRatingDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        DeleteMediaDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                showDeleteDialog = false
                viewModel.deleteFromLibrary { onBackClick() }
            }
        )
    }

    if (showUnwatchSeasonDialog && season != null) {
        AlertDialog(
            onDismissRequest = { showUnwatchSeasonDialog = false },
            title = { Text("Mark Season Unwatched?", color = TextPrimary) },
            text = { Text("This will reset watch progress for all episodes in ${season.name}.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showUnwatchSeasonDialog = false
                        viewModel.toggleSeasonWatched(season.id, false)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = Color.Black)
                ) {
                    Text("Unwatch Season", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnwatchSeasonDialog = false }) { Text("Cancel", color = TextMuted) }
            },
            containerColor = SurfaceDark
        )
    }
}

@Composable
fun EpisodeChecklistItem(
    episode: EpisodeModel,
    isWatched: Boolean,
    isNext: Boolean,
    canToggle: Boolean,
    onToggleWatched: (Boolean) -> Unit
) {
    val epCode = String.format(Locale.US, "E%02d", episode.episodeNumber)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isNext) SurfaceDark else SurfaceCard)
            .border(1.dp, if (isNext) PrimaryGold else SurfaceCardBorder, RoundedCornerShape(10.dp))
            .clickable(enabled = canToggle) { onToggleWatched(!isWatched) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Episode code badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    when {
                        isWatched -> StatusWatched.copy(alpha = 0.2f)
                        isNext -> PrimaryGold.copy(alpha = 0.2f)
                        else -> SurfaceDark
                    }
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = epCode,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isWatched -> StatusWatched
                        isNext -> PrimaryGold
                        else -> TextMuted
                    }
                )
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = episode.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isNext || isWatched) FontWeight.Bold else FontWeight.Medium,
                        color = if (isWatched) TextSecondary else TextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (isNext) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PrimaryGold)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "NEXT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }

            val epMeta = listOfNotNull(
                episode.airDate?.takeIf { it.isNotBlank() },
                episode.runtime?.let { "${it}m" }
            ).joinToString(" · ")
            if (epMeta.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = epMeta,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                )
            }

            if (!episode.overview.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = episode.overview,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (canToggle) {
            Spacer(modifier = Modifier.width(4.dp))
            Checkbox(
                checked = isWatched,
                onCheckedChange = onToggleWatched,
                colors = CheckboxDefaults.colors(
                    checkedColor = StatusWatched,
                    uncheckedColor = TextMuted
                )
            )
        }
    }
}
