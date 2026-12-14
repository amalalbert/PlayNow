package com.aac.playnow.domain.model

data class WatchedMedia(
    val mediaId: String,
    val mediaType: MediaType,
    val title: String,
    val posterPath: String?,
    val status: WatchStatus = WatchStatus.COMPLETED,
    val watchedAtTimestamp: Long = System.currentTimeMillis()
)
