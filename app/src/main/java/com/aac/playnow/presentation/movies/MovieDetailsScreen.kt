package com.aac.playnow.presentation.movies

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.aac.playnow.R
import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.presentation.components.CastAndCrewSection
import com.aac.playnow.presentation.components.ConfettiAnimation
import com.aac.playnow.presentation.components.ConfettiVisibility
import com.aac.playnow.presentation.components.RecommendationsSection
import com.aac.playnow.presentation.components.TrailerPlayer
import com.aac.playnow.presentation.components.WatchStatusSelector
import com.aac.playnow.utils.shimmer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MovieDetailsScreen(
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit = {},
    viewModel: MovieDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trailerState by viewModel.trailerState.collectAsStateWithLifecycle()
    val creditsState by viewModel.creditsState.collectAsStateWithLifecycle()
    val recommendationsState by viewModel.recommendationsState.collectAsStateWithLifecycle()
    val watchStatus by viewModel.watchStatus.collectAsStateWithLifecycle()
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

    Box(modifier = Modifier.fillMaxSize()) {
        // Confetti Celebration Overlay when Series is Completed
        AnimatedVisibility(
            modifier = Modifier
                .zIndex(2f),
            visible = showConfetti == ConfettiVisibility.VISIBLE,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            ConfettiAnimation(
                modifier = Modifier
                    .fillMaxSize()
            )
        }

        MovieDetailsContent(
            uiState = uiState,
            onBack = onBack,
            trailerState = trailerState,
            creditsState = creditsState,
            recommendationsState = recommendationsState,
            watchStatus = watchStatus,
            onSelectStatus = viewModel::selectWatchStatus,
            onRecommendationClick = onMovieClick
        )
    }
}

@Composable
fun MovieDetailsContent(
    uiState: MovieDetailsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailerState: TrailerUiState = TrailerUiState.Loading,
    creditsState: CreditsUiState = CreditsUiState.Loading,
    recommendationsState: RecommendationsUiState<Movie> = RecommendationsUiState.Loading,
    watchStatus: WatchStatus = WatchStatus.NOT_WATCHED,
    onSelectStatus: (WatchStatus) -> Unit = {},
    onRecommendationClick: (String) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Sticky Top Header Bar (Back button, WatchStatusSelector, MOVIE Badge)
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

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.movie_caps),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        when (uiState) {
            is MovieDetailsUiState.Loading -> {
                MovieDetailsShimmer()
            }

            is MovieDetailsUiState.Error -> {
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

            is MovieDetailsUiState.Success -> {
                MovieDetailInfo(
                    movie = uiState.movie,
                    trailerState = trailerState,
                    creditsState = creditsState,
                    recommendationsState = recommendationsState,
                    onRecommendationClick = onRecommendationClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MovieDetailsShimmer(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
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
                .height(28.dp)
                .shimmer(8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .shimmer(8.dp)
        )
    }
}

@Composable
private fun MovieDetailInfo(
    movie: Movie,
    modifier: Modifier = Modifier,
    trailerState: TrailerUiState = TrailerUiState.Loading,
    creditsState: CreditsUiState = CreditsUiState.Loading,
    recommendationsState: RecommendationsUiState<Movie> = RecommendationsUiState.Loading,
    onRecommendationClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val posterUrl = movie.posterPath?.let { path ->
        if (path.startsWith(stringResource(R.string.prefix_http))) path else stringResource(R.string.poster_url)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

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
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        )

        Text(
            text = movie.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        if (movie.durationMinutes > 0) {
            Text(
                text = stringResource(R.string.duration_mins, movie.durationMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = movie.description,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Trailer",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        when (trailerState) {
            is TrailerUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .shimmer(12.dp)
                )
            }

            is TrailerUiState.Ready -> {
                TrailerPlayer(
                    trailer = trailerState.trailer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Cast and Crew Section
        CastAndCrewSection(creditsState = creditsState)

        // Recommendations Section
        RecommendationsSection(
            recommendationsState = recommendationsState,
            onItemClick = onRecommendationClick
        )
    }
}
