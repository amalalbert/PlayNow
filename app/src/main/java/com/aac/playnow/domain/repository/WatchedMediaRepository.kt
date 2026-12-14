package com.aac.playnow.domain.repository

import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.domain.model.WatchedMedia
import kotlinx.coroutines.flow.Flow

interface WatchedMediaRepository {
    fun isWatched(mediaId: String, mediaType: String): Flow<Boolean>

    fun observeWatchStatus(mediaId: String, mediaType: String): Flow<WatchStatus>

    fun observeWatchedMedia(): Flow<List<WatchedMedia>>

    suspend fun markAsWatched(item: WatchedMedia)

    suspend fun setWatchStatus(item: WatchedMedia, status: WatchStatus)

    suspend fun unmarkAsWatched(mediaId: String, mediaType: String)

    fun observeWatchedEpisodes(tvShowId: String): Flow<List<WatchedEpisode>>

    suspend fun toggleWatchedEpisode(episode: WatchedEpisode)

    suspend fun markAllEpisodesCompleted(tvShowId: String, episodes: List<WatchedEpisode>)

    suspend fun clearAllEpisodesForShow(tvShowId: String)
}
