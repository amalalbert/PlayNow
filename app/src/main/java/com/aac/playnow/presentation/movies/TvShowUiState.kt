package com.aac.playnow.presentation.movies

import androidx.compose.runtime.Immutable
import com.aac.playnow.domain.model.TvShow

@Immutable
data class TvShowUiState(
    val tvShows: List<TvShow> = emptyList(),
    val query: String = "",
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
