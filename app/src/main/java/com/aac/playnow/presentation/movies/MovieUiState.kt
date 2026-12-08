package com.aac.playnow.presentation.movies

import com.aac.playnow.domain.model.Movie


data class MovieUiState(
    val movies: List<Movie> = emptyList(),
    val query: String = "",
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
