package com.aac.playnow.utils

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.CancellationException

@Composable
fun Modifier.shimmer(cornerRadius: Dp = 8.dp): Modifier {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.White.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition()
    val transitionAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            )
        ),
        label = "Shimmer"
    )

    return this.drawWithCache {
        val brush = Brush.linearGradient(
            colors = shimmerColors,
            start = Offset(transitionAnim, 0f),
            end = Offset(transitionAnim + size.width / 1.5f, size.height)
        )

        val cornerPx = cornerRadius.toPx()
        onDrawWithContent {
            drawRoundRect(
                brush = brush,
                cornerRadius = CornerRadius(cornerPx, cornerPx),
                size = size
            )
        }
    }
}

suspend fun LazyListState.scrollToTopSafely() {
    withFrameNanos { }
    // No items available
    if (layoutInfo.totalItemsCount == 0) return

    // Already at the actual top
    if (firstVisibleItemIndex == 0 &&
        firstVisibleItemScrollOffset == 0
    ) return

    try {
        // Works even when item 0 is completely invisible
        scrollToItem(
            index = 0,
            scrollOffset = 0
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: IllegalArgumentException) {
        // Handle an invalid index caused by concurrent list changes
    }
}