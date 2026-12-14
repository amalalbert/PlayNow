package com.aac.playnow.data.model

import androidx.room.Entity

@Entity(
    tableName = "watched_episodes",
    primaryKeys = ["tvShowId", "seasonNumber", "episodeId"]
)
data class WatchedEpisodeEntity(
    val tvShowId: String,
    val seasonNumber: Int,
    val episodeId: String,
    val episodeNumber: Int,
    val isCompleted: Boolean = true
)
