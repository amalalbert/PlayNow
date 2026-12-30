package com.aac.playnow.presentation.movies

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.presentation.components.AboutDialog
import com.aac.playnow.presentation.components.AnimatedEmptyState
import com.aac.playnow.presentation.components.NetworkOfflineBanner
import com.aac.playnow.utils.ConcurrentExecutionGuard
import com.aac.playnow.utils.scrollToTopSafely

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
    val watchedMediaList by movieViewModel.watchedMedia.collectAsStateWithLifecycle()

    val movieListState = rememberLazyListState()
    val tvListState = rememberLazyListState()
    val watchedListState = rememberLazyListState()

    LaunchedEffect(movieState.query, movieState.movies) {
        movieListState.scrollToTopSafely()
    }

    LaunchedEffect(tvState.query, tvState.tvShows) {
        tvListState.scrollToTopSafely()
    }

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }

    if (showAboutDialog) {
        AboutDialog(
            onDismiss = { showAboutDialog = false }
        )
    }

    val activeQuery = movieState.query.ifEmpty { tvState.query }

    fun updateSearchQuery(newQuery: String) {
        movieViewModel.onSearchQueryChanged(newQuery)
        tvShowViewModel.onSearchQueryChanged(newQuery)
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showAboutDialog = true }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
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
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(
                onClick = onExploreClick,
            ) {
                Text(
                    text = "Explore All",
                    color = MaterialTheme.colorScheme.primary,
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
        val textSelectionColors = TextSelectionColors(
            handleColor = MaterialTheme.colorScheme.primary,
            backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
        CompositionLocalProvider(
            LocalTextSelectionColors provides textSelectionColors
        ) {
            // Shared Global Search Bar across both Tabs
            OutlinedTextField(
                value = activeQuery,
                onValueChange = { updateSearchQuery(it) },
                label = { Text(stringResource(R.string.search_hint)) },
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
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                    unfocusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = MaterialTheme.colorScheme.primary,
                    unfocusedTextColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        // Demarcation Tabs: MOVIES vs TV SHOWS vs WATCHED
        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text(stringResource(R.string.movies), fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text(stringResource(R.string.tv_shows), fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIndex == 2,
                onClick = { selectedTabIndex = 2 },
                text = {
                    Text(
                        stringResource(R.string.watched_count, watchedMediaList.size),
                        fontWeight = FontWeight.Bold
                    )
                }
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
            when (tabIndex) {
                0 -> {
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
                                text = stringResource(
                                    R.string.movies_found,
                                    movieState.movies.size
                                ),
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
                            Box(modifier = Modifier.fillMaxSize()) {
                                val showEmptyMovies =
                                    movieState.movies.isEmpty() && !movieState.isRefreshing && !movieState.isLoading

                                LazyColumn(
                                    state = movieListState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .alpha(if (showEmptyMovies || movieState.isLoading) 0f else 1f),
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
                                                if (path.startsWith(stringResource(R.string.prefix_http))) path else stringResource(
                                                    R.string.poster_url_w185,
                                                    path
                                                )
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
                                                        CircularProgressIndicator()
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

                                if (movieState.isLoading) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                } else if (showEmptyMovies) {
                                    AnimatedEmptyState(
                                        title = if (movieState.query.isBlank()) stringResource(R.string.no_movies_stored) else stringResource(
                                            R.string.no_matching_movies
                                        ),
                                        message = if (movieState.query.isBlank()) {
                                            stringResource(R.string.no_cached_movies)
                                        } else {
                                            stringResource(
                                                R.string.no_matching_movies_found_for_query,
                                                movieState.query
                                            )
                                        },
                                        icon = Icons.Filled.Search,
                                        containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.secondaryContainer,
                                        actionLabel = if (movieState.query.isNotBlank()) stringResource(
                                            R.string.clear_search
                                        ) else null,
                                        onActionClick = if (movieState.query.isNotBlank()) {
                                            { updateSearchQuery("") }
                                        } else null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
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
                                text = stringResource(
                                    R.string.tv_shows_found_for_query,
                                    tvState.tvShows.size
                                ),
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
                            Box(modifier = Modifier.fillMaxSize()) {
                                val showEmptyTv =
                                    tvState.tvShows.isEmpty() && !tvState.isRefreshing && !tvState.isLoading

                                LazyColumn(
                                    state = tvListState,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .alpha(if (showEmptyTv || tvState.isLoading) 0f else 1f),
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
                                                if (path.startsWith(stringResource(R.string.prefix_http))) path else stringResource(
                                                    R.string.poster_url_w185,
                                                    path
                                                )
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
                                                        CircularProgressIndicator()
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
                                                            text = stringResource(R.string.tv_show_caps),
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

                                if (tvState.isLoading) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                } else if (showEmptyTv) {
                                    AnimatedEmptyState(
                                        title = if (tvState.query.isBlank()) stringResource(R.string.no_tv_shows_stored) else stringResource(
                                            R.string.no_matching_tv_shows
                                        ),
                                        message = if (tvState.query.isBlank()) {
                                            stringResource(R.string.no_tv_shows_cached)
                                        } else {
                                            stringResource(
                                                R.string.no_matching_tv_shows_found_for_query,
                                                tvState.query
                                            )
                                        },
                                        icon = Icons.Filled.Search,
                                        containerColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        actionLabel = if (tvState.query.isNotBlank()) stringResource(
                                            R.string.clear_search
                                        ) else null,
                                        onActionClick = if (tvState.query.isNotBlank()) {
                                            { updateSearchQuery("") }
                                        } else null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // WATCHED TAB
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
                                text = stringResource(
                                    R.string.watched_items_count,
                                    watchedMediaList.size
                                ),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (watchedMediaList.isEmpty()) {
                            AnimatedEmptyState(
                                title = stringResource(R.string.no_watched_items),
                                message = stringResource(R.string.empty_state_message),
                                icon = Icons.Filled.Check,
                                containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                contentColor = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyColumn(
                                state = watchedListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    items = watchedMediaList,
                                    key = { "${it.mediaType.name}:${it.mediaId}" }
                                ) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                ConcurrentExecutionGuard.run("watched_item_${item.mediaId}") {
                                                    when (item.mediaType) {
                                                        MediaType.MOVIE -> onMovieClick(item.mediaId)
                                                        MediaType.TV_SHOW -> onTvShowClick(item.mediaId)
                                                    }
                                                }
                                            }
                                            .padding(vertical = 4.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val posterUrl = item.posterPath?.let { path ->
                                            if (path.startsWith(stringResource(R.string.prefix_http))) path else stringResource(
                                                R.string.poster_url_w185,
                                                path
                                            )
                                        }

                                        MoviePoster(
                                            imageUrl = posterUrl,
                                            contentDescription = item.title,
                                            modifier = Modifier.size(50.dp, 75.dp)
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    modifier = Modifier.weight(1f)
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
                                                        text = item.mediaType.name.replace(
                                                            "_",
                                                            " "
                                                        ),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(
                                                            horizontal = 6.dp,
                                                            vertical = 2.dp
                                                        )
                                                    )
                                                }
                                            }

                                            Text(
                                                text = stringResource(R.string.marked_as_watched),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
