package com.aac.playnow.data.model

import com.aac.playnow.domain.model.MediaType

data class WatchedMedia(
    val mediaId: String,
    val mediaType: MediaType, // "MOVIE" or "TV_SHOW"
    val title: String,
    val posterPath: String?,
    val watchedAtTimestamp: Long = System.currentTimeMillis()
)

data class WatchedMediaUiState(
    val watchedMedia: List<WatchedMedia> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)