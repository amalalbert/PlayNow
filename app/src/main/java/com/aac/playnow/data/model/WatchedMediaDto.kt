package com.aac.playnow.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WatchedMediaDto(
    @SerialName("media_id")
    val mediaId: String,
    @SerialName("media_type")
    val mediaType: String, // "MOVIE" or "TV_SHOW"
    @SerialName("title")
    val title: String,
    @SerialName("poster_path")
    val posterPath: String?,
    @SerialName("watched_at")
    val watchedAtTimestamp: Long = System.currentTimeMillis()
)