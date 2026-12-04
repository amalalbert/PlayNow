package com.aac.playnow.presentation.movies

sealed interface MovieUiEffect {

    data class ShowSnackbar(
        val message: String
    ) : MovieUiEffect

    data class NavigateToDetails(
        val movieId: String
    ) : MovieUiEffect
}