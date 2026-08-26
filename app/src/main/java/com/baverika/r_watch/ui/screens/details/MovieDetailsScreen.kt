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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.baverika.r_watch.data.local.entity.WatchStatus
import com.baverika.r_watch.ui.components.PosterFallbackUI
import com.baverika.r_watch.ui.components.StatusBadge
import com.baverika.r_watch.ui.theme.DarkBg
import com.baverika.r_watch.ui.theme.PrimaryGold
import com.baverika.r_watch.ui.theme.StatusDropped
import com.baverika.r_watch.ui.theme.SurfaceCard
import com.baverika.r_watch.ui.theme.SurfaceCardBorder
import com.baverika.r_watch.ui.theme.SurfaceDark
import com.baverika.r_watch.ui.theme.TextMuted
import com.baverika.r_watch.ui.theme.TextPrimary
import com.baverika.r_watch.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailsScreen(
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
    var isStatusMenuExpanded by remember { mutableStateOf(false) }

    val media = uiState.mediaModel
    val userMedia = uiState.userMediaWithMedia?.userMedia

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        if (uiState.isLoading || media == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryGold)
            }
            return@Box
        }

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp)
        ) {
            // Hero Backdrop Image Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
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

                // Dark gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    DarkBg
                                )
                            )
                        )
                )

                // Top Bar Back button & Refresh Metadata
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
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Metadata", tint = PrimaryGold)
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

            // Poster & Key Info Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-40).dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Poster artwork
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

                    // Title & Quick Metadata
                    Column(
                        modifier = Modifier.padding(bottom = 4.dp)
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

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (media.year != null) {
                                Text("${media.year}", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            }
                            if (media.runtime != null) {
                                val hrs = media.runtime / 60
                                val mins = media.runtime % 60
                                val runtimeText = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
                                Text(" · $runtimeText", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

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

                // Add to R-Watch or Watch Status Controls
                Column(modifier = Modifier.offset(y = (-20).dp)) {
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
                        // User Status Picker Button & My Rating
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Status Picker Button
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

                            // My Rating Button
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

                // Genres Chips
                if (media.genres.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        media.genres.forEach { genre ->
                            SuggestionChip(
                                onClick = {},
                                label = { Text(genre.name, fontSize = 11.sp) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                // Director & Cast
                if (!media.director.isNullOrBlank() || !media.castSummary.isNullOrBlank()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!media.director.isNullOrBlank()) {
                                Text("Director", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text(media.director, style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold))
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            if (!media.castSummary.isNullOrBlank()) {
                                Text("Cast", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text(media.castSummary, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                            }
                        }
                    }
                }

                // Overview
                if (!media.overview.isNullOrBlank()) {
                    Text("Overview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary), modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    Text(media.overview, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp))
                }

                // Private User Notes Section
                if (userMedia != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    UserNotesEditor(
                        initialNotes = userMedia.notes ?: "",
                        onSaveNotes = { viewModel.updateNotes(it) }
                    )
                }
            }
        }
    }

    // My Rating Dialog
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
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = SurfaceDark
        )
    }
}

@Composable
fun UserNotesEditor(
    initialNotes: String,
    onSaveNotes: (String) -> Unit
) {
    var notesText by remember(initialNotes) { mutableStateOf(initialNotes) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("My Notes", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                placeholder = { Text("Add private notes...", color = TextMuted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGold,
                    unfocusedBorderColor = SurfaceCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onSaveNotes(notesText) },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save Notes", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun RatingDialog(
    currentRating: Float,
    onDismiss: () -> Unit,
    onConfirmRating: (Float) -> Unit
) {
    var ratingValue by remember { mutableFloatStateOf(currentRating) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personal Rating", color = TextPrimary) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.1f / 10", ratingValue),
                    style = MaterialTheme.typography.titleLarge.copy(color = PrimaryGold, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Slider(
                    value = ratingValue,
                    onValueChange = { ratingValue = (it * 2).toInt() / 2f }, // step 0.5
                    valueRange = 1.0f..10.0f,
                    colors = SliderDefaults.colors(thumbColor = PrimaryGold, activeTrackColor = PrimaryGold)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmRating(ratingValue) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = Color.Black)
            ) {
                Text("Save Rating", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        },
        containerColor = SurfaceDark
    )
}
