package com.aac.playnow.domain.model

data class MediaSearchResult(
    val id: String,
    val title: String,
    val description: String,
    val posterPath: String?,
    val mediaType: MediaType
)