package com.aac.playnow.domain.repository

import com.aac.playnow.data.datasource.local.WatchedMediaLocalDataSource
import com.aac.playnow.data.mapper.toDomain
import com.aac.playnow.data.mapper.toEntity
import com.aac.playnow.domain.model.WatchedMedia
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WatchedMediaRepositoryImpl @Inject constructor(
    private val localDataSource: WatchedMediaLocalDataSource
) : WatchedMediaRepository {

    override fun isWatched(
        mediaId: String,
        mediaType: String
    ): Flow<Boolean> {
        return localDataSource.isWatched(mediaId, mediaType)
    }

    override fun observeWatchedMedia(): Flow<List<WatchedMedia>> {
        return localDataSource.observeWatchedMedia().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun markAsWatched(item: WatchedMedia) {
        localDataSource.markAsWatched(item.toEntity())
    }

    override suspend fun unmarkAsWatched(mediaId: String, mediaType: String) {
        localDataSource.unmarkAsWatched(mediaId, mediaType)
    }
}
