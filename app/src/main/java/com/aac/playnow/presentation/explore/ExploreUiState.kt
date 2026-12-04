package com.aac.playnow.presentation.explore

import com.aac.playnow.domain.model.MediaSearchResult

data class ExploreUiState(
    val query: String = "",
    val results: List<MediaSearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)