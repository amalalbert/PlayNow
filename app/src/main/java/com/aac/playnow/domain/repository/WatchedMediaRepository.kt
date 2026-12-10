package com.aac.playnow.domain.repository

import com.aac.playnow.domain.model.WatchedMedia
import kotlinx.coroutines.flow.Flow

interface WatchedMediaRepository {
    fun isWatched(mediaId: String, mediaType: String): Flow<Boolean>

    fun observeWatchedMedia(): Flow<List<WatchedMedia>>

    suspend fun markAsWatched(item: WatchedMedia)

    suspend fun unmarkAsWatched(mediaId: String, mediaType: String)
}
