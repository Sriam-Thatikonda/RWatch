package com.baverika.r_watch.ui.screens.details

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.ui.components.PosterFallbackUI
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.SurfaceCard
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextPrimary
import com.baverika.r_watch.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun MovieDetailsScreen(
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
    var isStatusMenuExpanded by remember { mutableStateOf(false) }

    val media = uiState.mediaModel
    val userMedia = uiState.userMediaWithMedia?.userMedia

    if (uiState.isLoading && media == null) {
        DetailsLoadingState(onBackClick = onBackClick)
        return
    }

    if (media == null) {
        DetailsErrorState(
            message = uiState.errorMessage ?: "Movie details are unavailable.",
            onRetry = { viewModel.loadDetails(mediaId) },
            onBackClick = onBackClick
        )
        return
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(scrollState)
            .padding(bottom = 24.dp)
    ) {
        // Hero Backdrop Image + overlapping Poster Header
        Box(modifier = Modifier.fillMaxWidth()) {
            DetailsHeroBackdrop(
                backdropPath = media.backdropPath,
                title = media.title,
                height = 240.dp,
                isRefreshingMetadata = uiState.isRefreshingMetadata,
                showDeleteAction = userMedia != null,
                onBackClick = onBackClick,
                onRefreshClick = { viewModel.refreshMetadata() },
                onDeleteClick = { showDeleteDialog = true }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 170.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .width(110.dp)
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

                Spacer(modifier = Modifier.width(16.dp))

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

                    if (!media.originalTitle.isNullOrBlank() && media.originalTitle != media.title) {
                        Text(
                            text = media.originalTitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    val metaParts = buildList {
                        media.year?.let { add(it.toString()) }
                        media.runtime?.let { rt ->
                            val hrs = rt / 60
                            val mins = rt % 60
                            add(if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m")
                        }
                    }
                    if (metaParts.isNotEmpty()) {
                        Text(
                            text = metaParts.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            DetailsLibraryActions(
                userMedia = userMedia,
                isStatusMenuExpanded = isStatusMenuExpanded,
                onStatusMenuExpandedChange = { isStatusMenuExpanded = it },
                onAddToLibrary = { viewModel.addToLibrary(WatchStatus.PLAN_TO_WATCH) },
                onSelectStatus = { viewModel.updateStatus(it) },
                onOpenRatingDialog = { showRatingDialog = true }
            )

            Spacer(modifier = Modifier.height(14.dp))

            GenreChipsRow(genres = media.genres)

            if (!media.director.isNullOrBlank() || !media.castSummary.isNullOrBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurfaceCardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (!media.director.isNullOrBlank()) {
                            Text("Director", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            Text(
                                text = media.director,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            if (!media.castSummary.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                        if (!media.castSummary.isNullOrBlank()) {
                            Text("Cast", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            Text(
                                text = media.castSummary,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    }
                }
            }

            if (!media.overview.isNullOrBlank()) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
                Text(
                    text = media.overview,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                )
            }

            if (userMedia != null) {
                Spacer(modifier = Modifier.height(16.dp))
                UserNotesEditor(
                    initialNotes = userMedia.notes ?: "",
                    onSaveNotes = { viewModel.updateNotes(it) }
                )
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
}
