package com.aac.playnow.domain.model

data class WatchedEpisode(
    val tvShowId: String,
    val seasonNumber: Int,
    val episodeId: String,
    val episodeNumber: Int,
    val isCompleted: Boolean = true
)
