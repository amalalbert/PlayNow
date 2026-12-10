package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.WatchedMediaEntity
import kotlinx.coroutines.flow.Flow

interface WatchedMediaLocalDataSource {
    fun isWatched(mediaId: String, mediaType: String): Flow<Boolean>

    fun observeWatchedMedia(): Flow<List<WatchedMediaEntity>>

    suspend fun markAsWatched(item: WatchedMediaEntity)

    suspend fun unmarkAsWatched(mediaId: String, mediaType: String)
}