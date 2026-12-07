package com.aac.playnow.presentation.movies

import com.aac.playnow.domain.model.Trailer

sealed interface TrailerUiState {

    data object Loading : TrailerUiState

    data class Ready(
        val trailer: Trailer?
    ) : TrailerUiState
}