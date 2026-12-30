package com.aac.playnow.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.aac.playnow.R
import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.model.TvShow
import com.aac.playnow.presentation.movies.RecommendationsUiState
import com.aac.playnow.utils.ConcurrentExecutionGuard
import com.aac.playnow.utils.shimmer

@Composable
fun <T> RecommendationsSection(
    recommendationsState: RecommendationsUiState<T>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.you_may_also_like)
) {
    val items = (recommendationsState as? RecommendationsUiState.Ready)?.items ?: return
    if (items.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = items,
                key = { item ->
                    when (item) {
                        is Movie -> item.id
                        is TvShow -> item.id
                        else -> item.hashCode()
                    }
                }
            ) { item ->
                val id = when (item) {
                    is Movie -> item.id
                    is TvShow -> item.id
                    else -> return@items
                }
                val movieTitle = when (item) {
                    is Movie -> item.title
                    is TvShow -> item.title
                    else -> ""
                }
                val posterPath = when (item) {
                    is Movie -> item.posterPath
                    is TvShow -> item.posterPath
                    else -> null
                }
                val posterUrl = posterPath?.let { path ->
                    if (path.startsWith(stringResource(R.string.prefix_http))) path else stringResource(
                        R.string.poster_url_w185,
                        path
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            ConcurrentExecutionGuard.run("recommendation_$id") {
                                onItemClick(id)
                            }
                        }
                        .padding(4.dp)
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(posterUrl)
                            .crossfade(true)
                            .build(),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .size(110.dp, 165.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .shimmer(16.dp)
                            )
                        },
                        error = {
                            Box(
                                modifier = Modifier
                                    .size(110.dp, 165.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        },
                        contentDescription = movieTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(110.dp, 165.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = movieTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
