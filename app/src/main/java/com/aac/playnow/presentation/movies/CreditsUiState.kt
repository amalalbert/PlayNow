package com.aac.playnow.presentation.movies

import androidx.compose.runtime.Immutable
import com.aac.playnow.domain.model.Credits

@Immutable
sealed interface CreditsUiState {
    data object Loading : CreditsUiState
    data class Ready(val credits: Credits?) : CreditsUiState
}
