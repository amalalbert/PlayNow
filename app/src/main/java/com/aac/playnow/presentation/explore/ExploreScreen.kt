package com.aac.playnow.presentation.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aac.playnow.R
import com.aac.playnow.domain.model.MediaSearchResult
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.presentation.components.AnimatedEmptyState
import com.aac.playnow.presentation.components.NetworkOfflineBanner
import com.aac.playnow.presentation.movies.MoviePoster
import com.aac.playnow.utils.ConcurrentExecutionGuard
import com.aac.playnow.utils.scrollToTopSafely

@Composable
fun ExploreScreen(
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    onTvShowClick: (String) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val exploreListState = rememberLazyListState()

    LaunchedEffect(state.query, state.results, state.isLoading) {
        if (state.query.isNotEmpty() || state.results.isNotEmpty()) {
            exploreListState.scrollToTopSafely()
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = {
                    ConcurrentExecutionGuard.run("explore_back") {
                        onBack()
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back"
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = stringResource(R.string.explore_all_media),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineSmall
            )
        }

        NetworkOfflineBanner(
            errorMessage = state.errorMessage,
            onDismiss = { viewModel.dismissError() }
        )
        val textSelectionColors = TextSelectionColors(
            handleColor = MaterialTheme.colorScheme.primary,
            backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
        CompositionLocalProvider(
            LocalTextSelectionColors provides textSelectionColors
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(stringResource(R.string.search_movies_and_tv_shows))
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                    unfocusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = MaterialTheme.colorScheme.primary,
                    unfocusedTextColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                ),
                singleLine = true
            )
        }

        Text(
            text = stringResource(R.string.results_placeholder, state.results.size),
            style = MaterialTheme.typography.titleMedium
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val showEmptyExplore = state.results.isEmpty() && !state.isLoading

            LazyColumn(
                state = exploreListState,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (showEmptyExplore || state.isLoading) 0f else 1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = state.results,
                    key = { "${it.mediaType}:${it.id}" }
                ) { item ->
                    Box(modifier = Modifier.animateItem()) {
                        MediaResultRow(
                            item = item,
                            onClick = {
                                ConcurrentExecutionGuard.run("explore_media_${item.mediaType}_${item.id}") {
                                    when (item.mediaType) {
                                        MediaType.MOVIE ->
                                            onMovieClick(item.id)

                                        MediaType.TV_SHOW ->
                                            onTvShowClick(item.id)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (showEmptyExplore) {
                AnimatedEmptyState(
                    title = if (state.query.isBlank()) stringResource(R.string.no_media_available) else stringResource(
                        R.string.no_results_found
                    ),
                    message = if (state.query.isBlank()) {
                        stringResource(R.string.no_cached_movies_or_tv_shows_available)
                    } else {
                        stringResource(
                            R.string.no_matching_movies_or_tv_shows_found_for_query,
                            state.query
                        )
                    },
                    icon = Icons.Filled.Search,
                    containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondaryContainer,
                    actionLabel = if (state.query.isNotBlank()) stringResource(R.string.clear_search) else null,
                    onActionClick = if (state.query.isNotBlank()) {
                        { viewModel.onQueryChanged("") }
                    } else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun MediaResultRow(
    item: MediaSearchResult,
    onClick: () -> Unit
) {
    val posterUrl = item.posterPath?.let { path ->
        if (path.startsWith("http")) {
            path
        } else {
            stringResource(R.string.poster_url_w185)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        MoviePoster(
            imageUrl = posterUrl,
            contentDescription = item.title,
            modifier = Modifier.size(64.dp, 96.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium
            )

            Surface(
                color = if (item.mediaType == MediaType.MOVIE) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (item.mediaType == MediaType.MOVIE) {
                        stringResource(R.string.movie_caps)
                    } else {
                        stringResource(R.string.tv_show_caps)
                    },
                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = 3.dp
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (item.mediaType == MediaType.MOVIE) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3
            )
        }
    }
}
