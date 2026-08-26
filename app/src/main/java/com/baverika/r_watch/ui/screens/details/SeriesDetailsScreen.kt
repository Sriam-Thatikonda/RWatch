package com.baverika.r_watch.ui.screens.details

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.model.EpisodeModel
import com.baverika.r_watch.ui.components.PosterFallbackUI
import com.baverika.r_watch.ui.components.StatusBadge
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.SecondaryIndigo
import com.baverika.r_watch.ui.theme.StatusDropped
import com.baverika.r_watch.ui.theme.StatusWatched
import com.baverika.r_watch.ui.theme.SurfaceCard
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.SurfaceDark
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextPrimary
import com.baverika.r_watch.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeriesDetailsScreen(
    mediaId: String,
    viewModel: DetailsViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(mediaId) {
        viewModel.loadDetails(mediaId)
    }

    var showRatingDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUnwatchSeasonDialog by remember { mutableStateOf(false) }
    var isStatusMenuExpanded by remember { mutableStateOf(false) }

    val media = uiState.mediaModel
    val userMedia = uiState.userMediaWithMedia?.userMedia
    val progress = uiState.seriesProgress
    val season = uiState.currentSeasonModel

    if (uiState.isLoading || media == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryGold)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Hero Backdrop
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(SurfaceDark)
            ) {
                if (!media.backdropPath.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = media.backdropPath,
                        contentDescription = media.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, DarkBg)
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }

                    Row {
                        IconButton(
                            onClick = { viewModel.refreshMetadata() },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", tint = PrimaryGold)
                        }

                        if (userMedia != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = StatusDropped)
                            }
                        }
                    }
                }
            }
        }

        // Title & Header Info
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-30).dp),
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

                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )

                        Text(
                            text = "${media.seasons.size} Seasons · ${media.year ?: ""}",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                        )

                        if (media.rating != null && media.rating > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = PrimaryGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format("%.1f TMDB", media.rating),
                                    style = MaterialTheme.typography.labelMedium.copy(color = PrimaryGold, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                // Add or Status Controls
                Column(modifier = Modifier.offset(y = (-15).dp)) {
                    if (userMedia == null) {
                        Button(
                            onClick = { viewModel.addToLibrary(WatchStatus.PLAN_TO_WATCH) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("+ Add to R-Watch", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                Button(
                                    onClick = { isStatusMenuExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard, contentColor = TextPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder)
                                ) {
                                    StatusBadge(status = WatchStatus.fromString(userMedia.status))
                                }

                                DropdownMenu(
                                    expanded = isStatusMenuExpanded,
                                    onDismissRequest = { isStatusMenuExpanded = false },
                                    modifier = Modifier.background(SurfaceDark)
                                ) {
                                    WatchStatus.entries.forEach { st ->
                                        DropdownMenuItem(
                                            text = { Text(st.displayName, color = TextPrimary) },
                                            onClick = {
                                                viewModel.updateStatus(st)
                                                isStatusMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { showRatingDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder)
                            ) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = PrimaryGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (userMedia.personalRating != null) "My Rating: ${userMedia.personalRating}" else "Rate",
                                    color = PrimaryGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Progress Banner (Requirement #15)
                if (progress != null && progress.totalEpisodes > 0) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Overall Progress", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                                Text("${progress.percentageComplete}%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryGold))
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
            }
        }

        // Seasons Tabs
        if (media.seasons.isNotEmpty()) {
            item {
                ScrollableTabRow(
                    selectedTabIndex = media.seasons.indexOfFirst { it.seasonNumber == uiState.selectedSeasonNumber }.coerceAtLeast(0),
                    containerColor = SurfaceDark,
                    contentColor = PrimaryGold,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        val index = media.seasons.indexOfFirst { it.seasonNumber == uiState.selectedSeasonNumber }.coerceAtLeast(0)
                        if (index in tabPositions.indices) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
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

        // Season Bulk Actions Bar (Requirement #18)
        if (season != null && userMedia != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${season.name} (${season.episodes.size} Episodes)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                    )

                    Row {
                        TextButton(
                            onClick = { viewModel.toggleSeasonWatched(season.id, true) }
                        ) {
                            Icon(imageVector = Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp), tint = StatusWatched)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mark Season Watched", fontSize = 11.sp, color = StatusWatched, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = { showUnwatchSeasonDialog = true }
                        ) {
                            Icon(imageVector = Icons.Default.RemoveDone, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextMuted)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Unwatch", fontSize = 11.sp, color = TextMuted)
                        }
                    }
                }
            }

            // Episode List Checklist (Requirement #14 & #15)
            items(season.episodes) { ep ->
                val nextEp = progress?.nextEpisode
                val isNext = nextEp?.id == ep.id
                // We resolve watched state from overall progress
                val isWatched = progress != null && progress.nextEpisode?.id != ep.id && (nextEp == null || ep.seasonNumber < nextEp.seasonNumber || (ep.seasonNumber == nextEp.seasonNumber && ep.episodeNumber < nextEp.episodeNumber))

                EpisodeChecklistItem(
                    episode = ep,
                    isWatched = isWatched,
                    isNext = isNext,
                    onToggleWatched = { watched ->
                        viewModel.toggleEpisodeWatched(ep.id, watched)
                    }
                )
            }
        }
    }

    // Rating Dialog
    if (showRatingDialog && userMedia != null) {
        RatingDialog(
            currentRating = userMedia.personalRating ?: 5.0f,
            onDismiss = { showRatingDialog = false },
            onConfirmRating = { newRating ->
                viewModel.updateRating(newRating)
                showRatingDialog = false
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Remove from R-Watch?", color = TextPrimary) },
            text = { Text("This removes your personal tracking data, including watch progress, rating and notes.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteFromLibrary { onBackClick() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDropped)
                ) {
                    Text("Remove", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = TextMuted) }
            },
            containerColor = SurfaceDark
        )
    }

    // Unwatch Season Bulk Confirmation Dialog (Requirement #18)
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
    onToggleWatched: (Boolean) -> Unit
) {
    val epCode = "E${String.format("%02d", episode.episodeNumber)}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isNext) SurfaceDark else SurfaceCard)
            .border(1.dp, if (isNext) PrimaryGold else SurfaceCardBorder, RoundedCornerShape(10.dp))
            .clickable { onToggleWatched(!isWatched) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Watched Status indicator icon (✓ watched, → next, ○ unwatched)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isWatched -> StatusWatched.copy(alpha = 0.2f)
                        isNext -> PrimaryGold.copy(alpha = 0.2f)
                        else -> SurfaceDark
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isWatched -> Icons.Default.CheckCircle
                    isNext -> Icons.Default.PlayArrow
                    else -> Icons.Default.RadioButtonUnchecked
                },
                contentDescription = null,
                tint = when {
                    isWatched -> StatusWatched
                    isNext -> PrimaryGold
                    else -> TextMuted
                },
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$epCode — ${episode.name}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isNext || isWatched) FontWeight.Bold else FontWeight.Normal,
                        color = if (isWatched) TextSecondary else TextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isNext) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PrimaryGold)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("NEXT", style = MaterialTheme.typography.labelSmall.copy(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                    }
                }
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

        Spacer(modifier = Modifier.width(8.dp))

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
