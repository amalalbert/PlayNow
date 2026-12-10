package com.aac.playnow.data.model

import androidx.room.Entity

@Entity(tableName = "watched_media", primaryKeys = ["mediaId", "mediaType"])
data class WatchedMediaEntity(
    val mediaId: String,
    val mediaType: String, // "MOVIE" or "TV_SHOW"
    val title: String,
    val posterPath: String?,
    val status: String = "COMPLETED", // "NOT_WATCHED", "WATCHING", "COMPLETED"
    val watchedAtTimestamp: Long = System.currentTimeMillis()
)
