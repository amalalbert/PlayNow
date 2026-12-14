package com.aac.playnow.domain.repository

import com.aac.playnow.data.datasource.local.WatchedMediaLocalDataSource
import com.aac.playnow.data.mapper.toDomain
import com.aac.playnow.data.mapper.toEntity
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedEpisode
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

    override fun observeWatchStatus(mediaId: String, mediaType: String): Flow<WatchStatus> {
        return localDataSource.observeWatchStatus(mediaId, mediaType).map { raw ->
            if (raw.isNullOrBlank()) {
                WatchStatus.NOT_WATCHED
            } else {
                try {
                    WatchStatus.valueOf(raw)
                } catch (_: Exception) {
                    WatchStatus.NOT_WATCHED
                }
            }
        }
    }

    override fun observeWatchedMedia(): Flow<List<WatchedMedia>> {
        return localDataSource.observeWatchedMedia().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun markAsWatched(item: WatchedMedia) {
        localDataSource.markAsWatched(item.copy(status = WatchStatus.COMPLETED).toEntity())
    }

    override suspend fun setWatchStatus(item: WatchedMedia, status: WatchStatus) {
        if (status == WatchStatus.NOT_WATCHED) {
            localDataSource.unmarkAsWatched(item.mediaId, item.mediaType.name)
        } else {
            localDataSource.markAsWatched(item.copy(status = status).toEntity())
        }
    }

    override suspend fun unmarkAsWatched(mediaId: String, mediaType: String) {
        localDataSource.unmarkAsWatched(mediaId, mediaType)
    }

    override fun observeWatchedEpisodes(tvShowId: String): Flow<List<WatchedEpisode>> {
        return localDataSource.observeWatchedEpisodes(tvShowId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleWatchedEpisode(episode: WatchedEpisode) {
        if (episode.isCompleted) {
            localDataSource.upsertWatchedEpisode(episode.toEntity())
        } else {
            localDataSource.deleteWatchedEpisode(episode.tvShowId, episode.seasonNumber, episode.episodeId)
        }
    }

    override suspend fun markAllEpisodesCompleted(tvShowId: String, episodes: List<WatchedEpisode>) {
        localDataSource.upsertWatchedEpisodes(episodes.map { it.copy(isCompleted = true).toEntity() })
    }

    override suspend fun clearAllEpisodesForShow(tvShowId: String) {
        localDataSource.deleteAllEpisodesForShow(tvShowId)
    }
}
