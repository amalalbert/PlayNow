package com.aac.playnow.data.model

data class Movie(
    val id: String,
    val title: String,
    val description: String,
    val durationMinutes: Int
)

data class MovieUiState(
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)