package com.aac.playnow.presentation.movies

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.aac.playnow.R
import com.aac.playnow.domain.model.Episode
import com.aac.playnow.domain.model.TvShow
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.presentation.components.CastAndCrewSection
import com.aac.playnow.presentation.components.ConfettiAnimation
import com.aac.playnow.presentation.components.ConfettiVisibility
import com.aac.playnow.presentation.components.MarkAllEpisodesConfirmationDialog
import com.aac.playnow.presentation.components.RecommendationsSection
import com.aac.playnow.presentation.components.TrailerPlayer
import com.aac.playnow.presentation.components.WatchStatusSelector
import com.aac.playnow.utils.shimmer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TvShowDetailsScreen(
    onBack: () -> Unit,
    onTvShowClick: (String) -> Unit = {},
    viewModel: TvShowDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trailerState by viewModel.trailerState.collectAsStateWithLifecycle()
    val creditsState by viewModel.creditsState.collectAsStateWithLifecycle()
    val recommendationsState by viewModel.recommendationsState.collectAsStateWithLifecycle()
    val watchStatus by viewModel.watchStatus.collectAsStateWithLifecycle()
    val watchedEpisodes by viewModel.watchedEpisodes.collectAsStateWithLifecycle()

    var showQuirkDialog by remember { mutableStateOf(false) }

    if (showQuirkDialog) {
        MarkAllEpisodesConfirmationDialog(
            onConfirm = {
                showQuirkDialog = false
                viewModel.markAllEpisodesAndShowCompleted()
            },
            onDismiss = { showQuirkDialog = false }
        )
    }

    TvShowDetailsContent(
        uiState = uiState,
        onSeasonSelect = viewModel::selectSeason,
        onBack = onBack,
        trailerState = trailerState,
        creditsState = creditsState,
        recommendationsState = recommendationsState,
        watchStatus = watchStatus,
        watchedEpisodes = watchedEpisodes,
        onSelectStatus = { newStatus ->
            if (newStatus == WatchStatus.COMPLETED) {
                showQuirkDialog = true
            } else {
                viewModel.selectWatchStatus(newStatus)
            }
        },
        onToggleEpisodeWatched = viewModel::toggleEpisodeCompletion,
        onRecommendationClick = onTvShowClick
    )
}

@Composable
fun TvShowDetailsContent(
    uiState: TvShowDetailsUiState,
    onSeasonSelect: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailerState: TrailerUiState = TrailerUiState.Loading,
    creditsState: CreditsUiState = CreditsUiState.Loading,
    recommendationsState: RecommendationsUiState<TvShow> = RecommendationsUiState.Loading,
    watchStatus: WatchStatus = WatchStatus.NOT_WATCHED,
    watchedEpisodes: List<WatchedEpisode> = emptyList(),
    onSelectStatus: (WatchStatus) -> Unit = {},
    onToggleEpisodeWatched: (Episode) -> Unit = {},
    onRecommendationClick: (String) -> Unit = {}
) {
    var selectedEpisodeForDetail by remember { mutableStateOf<Episode?>(null) }
    var showConfetti by remember { mutableStateOf(ConfettiVisibility.INVISIBLE) }
    LaunchedEffect(watchStatus) {
        withContext(Dispatchers.IO) {
            if (watchStatus == WatchStatus.COMPLETED) {
                showConfetti = ConfettiVisibility.VISIBLE
                delay(3500.milliseconds)
                showConfetti = ConfettiVisibility.INVISIBLE
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onBack
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WatchStatusSelector(
                        status = watchStatus,
                        onStatusSelected = onSelectStatus
                    )

                    // Demarcation Badge
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.tv_show_caps),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            when (uiState) {
                is TvShowDetailsUiState.Loading -> {
                    TvShowDetailsShimmer()
                }

                is TvShowDetailsUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                is TvShowDetailsUiState.Success -> {
                    TvShowDetailsSuccessContent(
                        successState = uiState,
                        onSeasonSelect = onSeasonSelect,
                        trailerState = trailerState,
                        creditsState = creditsState,
                        recommendationsState = recommendationsState,
                        watchedEpisodes = watchedEpisodes,
                        onToggleEpisodeWatched = onToggleEpisodeWatched,
                        onRecommendationClick = onRecommendationClick,
                        onEpisodeClick = { episode ->
                            selectedEpisodeForDetail = episode
                        }
                    )
                }
            }
        }

        // Confetti Celebration Overlay when Series is Completed
        if (showConfetti == ConfettiVisibility.VISIBLE) {
            ConfettiAnimation(
                modifier = Modifier
                    .fillMaxSize()
            )
        }

        // Episode Detail Snackbar Overlay
        AnimatedVisibility(
            visible = selectedEpisodeForDetail != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        ) {
            selectedEpisodeForDetail?.let { episode ->
                val isEpisodeWatched = watchedEpisodes.any {
                    it.episodeId == episode.id && it.isCompleted
                }

                Snackbar(
                    action = {
                        TextButton(onClick = { selectedEpisodeForDetail = null }) {
                            Text(
                                text = stringResource(R.string.dismiss),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    actionContentColor = MaterialTheme.colorScheme.primary
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.episode_details,
                                episode.episodeNumber,
                                episode.title
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (episode.durationMinutes > 0) {
                                Text(
                                    text = stringResource(
                                        R.string.runtime_mins,
                                        episode.durationMinutes
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                color = if (isEpisodeWatched) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isEpisodeWatched) "WATCHED" else "NOT WATCHED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEpisodeWatched) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = if (episode.overview.isNullOrBlank()) stringResource(R.string.detailed_overview_unavailable) else episode.overview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvShowDetailsSuccessContent(
    successState: TvShowDetailsUiState.Success,
    trailerState: TrailerUiState,
    creditsState: CreditsUiState,
    recommendationsState: RecommendationsUiState<TvShow>,
    onSeasonSelect: (Int) -> Unit,
    watchedEpisodes: List<WatchedEpisode>,
    onToggleEpisodeWatched: (Episode) -> Unit,
    onRecommendationClick: (String) -> Unit,
    onEpisodeClick: (Episode) -> Unit
) {
    val show = successState.tvShow
    val context = LocalContext.current
    val posterUrl = show.posterPath?.let { path ->
        if (path.startsWith(stringResource(R.string.prefix_http))) path else stringResource(R.string.poster_url)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Banner & Overview
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(posterUrl)
                        .crossfade(true)
                        .build(),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .shimmer(12.dp)
                        )
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_foreground),
                                contentDescription = null,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    },
                    contentDescription = show.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                )

                Text(
                    text = show.title,
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = show.description.ifBlank { stringResource(R.string.no_overview_available) },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Cast and Crew Section
        item {
            CastAndCrewSection(creditsState = creditsState)
        }

        // Recommendations Section
        item {
            RecommendationsSection(
                recommendationsState = recommendationsState,
                onItemClick = onRecommendationClick
            )
        }

        item {
            TrailerPlayer(
                trailer = (trailerState as? TrailerUiState.Ready)?.trailer,
                isLoading = trailerState is TrailerUiState.Loading
            )
        }

        // Seasons Sub-Menu Title & Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Seasons Sub-Menu",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                val numSeasons = show.numberOfSeasons.coerceAtLeast(1)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(numSeasons) { index ->
                        val seasonNumber = index + 1
                        val isSelected = seasonNumber == successState.selectedSeasonNumber
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSeasonSelect(seasonNumber) },
                            label = { Text(stringResource(R.string.season_with_number, seasonNumber)) }
                        )
                    }
                }
            }
        }

        // Episodes Sub-Menu Title & List
        item {
            Text(
                text = stringResource(R.string.episodes_sub_menu, successState.selectedSeasonNumber),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (successState.isLoadingSeason) {
            items(3) {
                EpisodeItemShimmer(modifier = Modifier.padding(vertical = 4.dp))
            }
        } else {
            val episodes = successState.currentSeason?.episodes.orEmpty()
            if (episodes.isEmpty()) {
                item {
                    Text(
                        text = stringResource(
                            R.string.episode_information_unavailable_for_season,
                            successState.selectedSeasonNumber
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(
                    items = episodes,
                    key = { it.id }
                ) { episode ->
                    val isCompleted = watchedEpisodes.any {
                        it.seasonNumber == successState.selectedSeasonNumber && it.episodeId == episode.id && it.isCompleted
                    }
                    EpisodeItem(
                        episode = episode,
                        isCompleted = isCompleted,
                        onToggleCompleted = { onToggleEpisodeWatched(episode) },
                        onClick = { onEpisodeClick(episode) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeItem(
    episode: Episode,
    isCompleted: Boolean,
    onToggleCompleted: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Clear,
                            contentDescription = "Toggle episode completion",
                            tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = stringResource(
                            R.string.episode_number_title,
                            episode.episodeNumber,
                            episode.title
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (episode.durationMinutes > 0) {
                    Text(
                        text = "${episode.durationMinutes}m",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (!episode.overview.isNullOrBlank()) {
                Text(
                    text = episode.overview,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TvShowDetailsShimmer(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .shimmer(12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(32.dp)
                .shimmer(8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .shimmer(6.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(16.dp)
                    .shimmer(6.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .height(24.dp)
                .shimmer(8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .size(width = 88.dp, height = 36.dp)
                        .shimmer(18.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(20.dp)
                .shimmer(8.dp)
        )

        repeat(3) {
            EpisodeItemShimmer()
        }
    }
}

@Composable
private fun EpisodeItemShimmer(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .shimmer(8.dp)
    )
}
