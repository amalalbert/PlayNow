package com.aac.playnow.presentation.movies

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import com.aac.playnow.presentation.components.AnimatedEmptyState
import com.aac.playnow.presentation.components.NetworkOfflineBanner
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.aac.playnow.R
import com.aac.playnow.utils.ConcurrentExecutionGuard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieScreen(
    onMovieClick: (String) -> Unit = {},
    onTvShowClick: (String) -> Unit = {},
    onExploreClick: () -> Unit = {},
    movieViewModel: MovieViewModel = hiltViewModel(),
    tvShowViewModel: TvShowViewModel = hiltViewModel()
) {
    val movieState by movieViewModel.uiState.collectAsStateWithLifecycle()
    val tvState by tvShowViewModel.uiState.collectAsStateWithLifecycle()

    val movieListState = rememberLazyListState()
    val tvListState = rememberLazyListState()

    LaunchedEffect(movieState.query) {
        movieListState.scrollToItem(0)
    }

    LaunchedEffect(tvState.query) {
        tvListState.scrollToItem(0)
    }

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    val activeQuery = movieState.query.ifEmpty { tvState.query }

    fun updateSearchQuery(newQuery: String) {
        movieViewModel.onSearchQueryChanged(newQuery)
        tvShowViewModel.onSearchQueryChanged(newQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    )
            )

            Text(
                text = "PlayNow",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.weight(1f))

            TextButton(
                onClick = onExploreClick,
            ) {
                Text(
                    text = "Explore All",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        NetworkOfflineBanner(
            errorMessage = if (selectedTabIndex == 0) movieState.errorMessage else tvState.errorMessage,
            onDismiss = if (selectedTabIndex == 0) {
                { movieViewModel.dismissError() }
            } else {
                { tvShowViewModel.dismissError() }
            }
        )

        // Shared Global Search Bar across both Tabs
        OutlinedTextField(
            value = activeQuery,
            onValueChange = { updateSearchQuery(it) },
            label = { Text("Search Movies & TV Shows") },
            trailingIcon = {
                if (activeQuery.isNotEmpty()) {
                    IconButton(onClick = { updateSearchQuery("") }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                cursorColor = MaterialTheme.colorScheme.onPrimary,
                focusedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
                focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                focusedLabelColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Demarcation Tabs: MOVIES vs TV SHOWS
        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("Movies", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("TV Shows", fontWeight = FontWeight.Bold) }
            )
        }

        AnimatedContent(
            targetState = selectedTabIndex,
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.TopStart,
            label = "catalogue_tab_transition",

            transitionSpec = {

                val direction =
                    if (targetState > initialState) 1 else -1

                (
                        slideInHorizontally(
                            animationSpec = tween(260),
                            initialOffsetX = { direction * it / 6 }
                        ) + fadeIn(
                            animationSpec = tween(220)
                        )
                        ) togetherWith (
                        slideOutHorizontally(
                            animationSpec = tween(180),
                            targetOffsetX = { -direction * it / 6 }
                        ) + fadeOut(
                            animationSpec = tween(150)
                        )
                        )
            }

        ) { tabIndex ->
            if (tabIndex == 0) {
                // MOVIES TAB
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Movies found: ${movieState.movies.size}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    PullToRefreshBox(
                        isRefreshing = movieState.isRefreshing,
                        onRefresh = {
                            ConcurrentExecutionGuard.run("refresh_movies", 1000L) {
                                movieViewModel.refreshMovies()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        AnimatedContent(
                            targetState = movieState.movies.isEmpty() && !movieState.isRefreshing,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(350)) + scaleIn(initialScale = 0.96f, animationSpec = tween(350))) togetherWith
                                        fadeOut(animationSpec = tween(250))
                            },
                            label = "movie_empty_vs_content_transition",
                            modifier = Modifier.fillMaxSize()
                        ) { showEmptyState ->
                            if (showEmptyState) {
                                AnimatedEmptyState(
                                    title = if (movieState.query.isBlank()) "No Movies Stored" else "No Matching Movies",
                                    message = if (movieState.query.isBlank()) {
                                        "No movies are currently cached. Pull down to refresh the list."
                                    } else {
                                        "No matching movies found for \"${movieState.query}\"."
                                    },
                                    icon = Icons.Filled.Search,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    actionLabel = if (movieState.query.isNotBlank()) "Clear Search" else null,
                                    onActionClick = if (movieState.query.isNotBlank()) {
                                        { updateSearchQuery("") }
                                    } else null,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                LazyColumn(
                                    state = movieListState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = movieState.movies,
                                        key = { it.id }
                                    ) { movie ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .animateItem()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    ConcurrentExecutionGuard.run("movie_item_${movie.id}") {
                                                        onMovieClick(movie.id)
                                                    }
                                                }
                                                .padding(vertical = 4.dp, horizontal = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val posterUrl = movie.posterPath?.let { path ->
                                                if (path.startsWith("http")) path else "https://image.tmdb.org/t/p/w185$path"
                                            }

                                            SubcomposeAsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current)
                                                    .data(posterUrl)
                                                    .crossfade(true)
                                                    .build(),
                                                loading = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(50.dp, 75.dp)
                                                            .background(
                                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                                shape = RoundedCornerShape(8.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                },
                                                error = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(50.dp, 75.dp)
                                                            .background(
                                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                                shape = RoundedCornerShape(8.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Image(
                                                            painter = painterResource(R.drawable.ic_launcher_foreground),
                                                            contentDescription = null,
                                                            modifier = Modifier.size(36.dp)
                                                        )
                                                    }
                                                },
                                                contentDescription = movie.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(50.dp, 75.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )

                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = movie.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    Surface(
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "MOVIE",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.padding(
                                                                horizontal = 6.dp,
                                                                vertical = 2.dp
                                                            )
                                                        )
                                                    }
                                                }

                                                Text(
                                                    text = movie.description,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // TV SHOWS TAB
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TV Shows found: ${tvState.tvShows.size}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    PullToRefreshBox(
                        isRefreshing = tvState.isRefreshing,
                        onRefresh = {
                            ConcurrentExecutionGuard.run("refresh_tv", 1000L) {
                                tvShowViewModel.refreshTvShows()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        AnimatedContent(
                            targetState = tvState.tvShows.isEmpty() && !tvState.isRefreshing,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(350)) + scaleIn(initialScale = 0.96f, animationSpec = tween(350))) togetherWith
                                        fadeOut(animationSpec = tween(250))
                            },
                            label = "tv_empty_vs_content_transition",
                            modifier = Modifier.fillMaxSize()
                        ) { showEmptyState ->
                            if (showEmptyState) {
                                AnimatedEmptyState(
                                    title = if (tvState.query.isBlank()) "No TV Shows Stored" else "No Matching TV Shows",
                                    message = if (tvState.query.isBlank()) {
                                        "No TV shows are currently cached. Pull down to refresh the list."
                                    } else {
                                        "No matching TV shows found for \"${tvState.query}\"."
                                    },
                                    icon = Icons.Filled.Search,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    actionLabel = if (tvState.query.isNotBlank()) "Clear Search" else null,
                                    onActionClick = if (tvState.query.isNotBlank()) {
                                        { updateSearchQuery("") }
                                    } else null,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                LazyColumn(
                                    state = tvListState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(
                                        items = tvState.tvShows,
                                        key = { it.id }
                                    ) { show ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .animateItem()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    ConcurrentExecutionGuard.run("tv_item_${show.id}") {
                                                        onTvShowClick(show.id)
                                                    }
                                                }
                                                .padding(vertical = 4.dp, horizontal = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val posterUrl = show.posterPath?.let { path ->
                                                if (path.startsWith("http")) path else "https://image.tmdb.org/t/p/w185$path"
                                            }

                                            SubcomposeAsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current)
                                                    .data(posterUrl)
                                                    .crossfade(true)
                                                    .build(),
                                                loading = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(50.dp, 75.dp)
                                                            .background(
                                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                                shape = RoundedCornerShape(8.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                },
                                                error = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(50.dp, 75.dp)
                                                            .background(
                                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                                shape = RoundedCornerShape(8.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Image(
                                                            painter = painterResource(R.drawable.ic_launcher_foreground),
                                                            contentDescription = null,
                                                            modifier = Modifier.size(36.dp)
                                                        )
                                                    }
                                                },
                                                contentDescription = show.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(50.dp, 75.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )

                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = show.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    Surface(
                                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "TV SHOW",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                            modifier = Modifier.padding(
                                                                horizontal = 6.dp,
                                                                vertical = 2.dp
                                                            )
                                                        )
                                                    }
                                                }

                                                Text(
                                                    text = show.description,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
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
        }
    }
}
