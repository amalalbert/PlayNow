package com.aac.playnow.presentation.movies

import com.aac.playnow.domain.model.WatchedMedia

data class WatchedMediaUiState(
    val watchedMedia: List<WatchedMedia> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
