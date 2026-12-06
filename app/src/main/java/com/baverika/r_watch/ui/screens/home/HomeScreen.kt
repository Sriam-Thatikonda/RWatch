package com.baverika.r_watch.ui.screens.home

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.data.local.model.UserMediaWithMedia
import com.baverika.r_watch.ui.components.MediaPosterCard
import com.baverika.r_watch.ui.components.PosterFallbackUI
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.SecondaryIndigo
import com.baverika.r_watch.ui.theme.StatusWatched
import com.baverika.r_watch.ui.theme.SurfaceCard
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.SurfaceDark
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextPrimary
import com.baverika.r_watch.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToMediaDetails: (String) -> Unit,
    onNavigateToSearch: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // App Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryGold, SecondaryIndigo)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = "R-Watch",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "R-WATCH",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Personal Media Tracker",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceCard)
                    .border(1.dp, SurfaceCardBorder, RoundedCornerShape(10.dp))
                    .clickable(onClick = onNavigateToSearch)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = PrimaryGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val hasContent = uiState.continueWatching.isNotEmpty() ||
                uiState.currentlyWatching.isNotEmpty() ||
                uiState.recentlyWatched.isNotEmpty() ||
                uiState.planToWatch.isNotEmpty()

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryGold)
                }
            }
            !hasContent -> {
                EmptyHomeState(onNavigateToSearch = onNavigateToSearch)
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // 1. Continue Watching
                    if (uiState.continueWatching.isNotEmpty()) {
                        item(key = "header_continue") {
                            SectionHeader("Continue Watching")
                        }
                        items(
                            items = uiState.continueWatching,
                            key = { "continue_${it.userMediaWithMedia.userMedia.id}" }
                        ) { item ->
                            ContinueWatchingCard(
                                item = item,
                                onCardClick = { onNavigateToMediaDetails(item.userMediaWithMedia.media.id) },
                                onMarkWatchedClick = { viewModel.markNextEpisodeWatched(item) }
                            )
                        }
                    }

                    // 2. Currently Watching
                    if (uiState.currentlyWatching.isNotEmpty()) {
                        item(key = "section_watching") {
                            SectionHeader("Currently Watching")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.currentlyWatching,
                                    key = { "watching_${it.userMedia.id}" }
                                ) { userMediaWithMedia ->
                                    MediaPosterCard(
                                        title = userMediaWithMedia.media.title,
                                        posterPath = userMediaWithMedia.media.posterPath,
                                        mediaType = userMediaWithMedia.media.mediaType,
                                        year = userMediaWithMedia.media.year,
                                        rating = userMediaWithMedia.userMedia.personalRating ?: userMediaWithMedia.media.rating,
                                        status = WatchStatus.fromString(userMediaWithMedia.userMedia.status),
                                        progressPercentage = uiState.seriesProgressMap[userMediaWithMedia.media.id],
                                        onClick = { onNavigateToMediaDetails(userMediaWithMedia.media.id) }
                                    )
                                }
                            }
                        }
                    }

                    // 3. Recently Watched Timeline
                    if (uiState.recentlyWatched.isNotEmpty()) {
                        item(key = "header_recent") {
                            SectionHeader("Recently Watched")
                        }
                        items(
                            items = uiState.recentlyWatched,
                            key = { "recent_${it.userMedia.id}" }
                        ) { item ->
                            RecentlyWatchedRow(
                                item = item,
                                onClick = { onNavigateToMediaDetails(item.media.id) }
                            )
                        }
                    }

                    // 4. Plan to Watch
                    if (uiState.planToWatch.isNotEmpty()) {
                        item(key = "section_plan") {
                            SectionHeader("Plan to Watch")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.planToWatch,
                                    key = { "plan_${it.userMedia.id}" }
                                ) { userMediaWithMedia ->
                                    MediaPosterCard(
                                        title = userMediaWithMedia.media.title,
                                        posterPath = userMediaWithMedia.media.posterPath,
                                        mediaType = userMediaWithMedia.media.mediaType,
                                        year = userMediaWithMedia.media.year,
                                        rating = userMediaWithMedia.media.rating,
                                        status = WatchStatus.fromString(userMediaWithMedia.userMedia.status),
                                        onClick = { onNavigateToMediaDetails(userMediaWithMedia.media.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            fontSize = 17.sp
        ),
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp)
    )
}

@Composable
fun ContinueWatchingCard(
    item: ContinueWatchingItem,
    onCardClick: () -> Unit,
    onMarkWatchedClick: () -> Unit
) {
    val media = item.userMediaWithMedia.media
    val progress = item.progressSummary
    val nextEp = progress.nextEpisode

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceDark)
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

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 15.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (nextEp != null) {
                    val epCode = String.format(Locale.US, "S%02dE%02d", nextEp.seasonNumber, nextEp.episodeNumber)
                    Text(
                        text = "$epCode — ${nextEp.name}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = PrimaryGold,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "All cached episodes watched",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = StatusWatched,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${progress.watchedEpisodes} / ${progress.totalEpisodes} episodes",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                    Text(
                        text = "${progress.percentageComplete}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { progress.percentageComplete / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryGold,
                    trackColor = SurfaceDark
                )

                if (nextEp != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onMarkWatchedClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Mark Watched",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mark Episode Watched",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentlyWatchedRow(
    item: UserMediaWithMedia,
    onClick: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }
    val timestamp = item.userMedia.dateCompleted ?: item.userMedia.updatedAt
    val dateStr = sdf.format(Date(timestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceCard)
            .border(1.dp, SurfaceCardBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(56.dp)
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
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (item.media.mediaType == "MOVIE") "Movie" else "TV Series",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                item.userMedia.personalRating?.let { rating ->
                    Text(" · ", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = PrimaryGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", rating),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PrimaryGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Text(
            text = dateStr,
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
fun EmptyHomeState(onNavigateToSearch: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = PrimaryGold,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Your R-Watch library is empty",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Search for a movie or TV series to get started tracking what you watch.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextMuted,
                    fontSize = 14.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onNavigateToSearch,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Search Movies & TV Shows", fontWeight = FontWeight.Bold)
            }
        }
    }
}
