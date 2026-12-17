package com.aac.playnow.presentation.movies

import androidx.compose.runtime.Immutable

@Immutable
sealed interface RecommendationsUiState<out T> {
    data object Loading : RecommendationsUiState<Nothing>
    data class Ready<T>(val items: List<T>) : RecommendationsUiState<T>
}
