package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.WatchedMediaEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomWatchedMediaLocalDataSource @Inject constructor(
    private val dao: WatchedMediaDao
) : WatchedMediaLocalDataSource {

    override fun isWatched(mediaId: String, mediaType: String): Flow<Boolean> {
        return dao.isWatched(mediaId, mediaType)
    }

    override fun observeWatchedMedia(): Flow<List<WatchedMediaEntity>> {
        return dao.observeWatchedMedia()
    }

    override suspend fun markAsWatched(item: WatchedMediaEntity) {
        dao.markAsWatched(item)
    }

    override suspend fun unmarkAsWatched(mediaId: String, mediaType: String) {
        dao.unmarkAsWatched(mediaId, mediaType)
    }
}
