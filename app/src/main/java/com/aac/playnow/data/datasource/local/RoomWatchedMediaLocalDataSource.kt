package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.WatchedEpisodeEntity
import com.aac.playnow.data.model.WatchedMediaEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomWatchedMediaLocalDataSource @Inject constructor(
    private val dao: WatchedMediaDao
) : WatchedMediaLocalDataSource {

    override fun isWatched(mediaId: String, mediaType: String): Flow<Boolean> {
        return dao.isWatched(mediaId, mediaType)
    }

    override fun observeWatchStatus(mediaId: String, mediaType: String): Flow<String?> {
        return dao.observeWatchStatus(mediaId, mediaType)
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

    override fun observeWatchedEpisodes(tvShowId: String): Flow<List<WatchedEpisodeEntity>> {
        return dao.observeWatchedEpisodes(tvShowId)
    }

    override suspend fun upsertWatchedEpisode(episode: WatchedEpisodeEntity) {
        dao.upsertWatchedEpisode(episode)
    }

    override suspend fun upsertWatchedEpisodes(episodes: List<WatchedEpisodeEntity>) {
        dao.upsertWatchedEpisodes(episodes)
    }

    override suspend fun deleteWatchedEpisode(tvShowId: String, seasonNumber: Int, episodeId: String) {
        dao.deleteWatchedEpisode(tvShowId, seasonNumber, episodeId)
    }

    override suspend fun deleteAllEpisodesForShow(tvShowId: String) {
        dao.deleteAllEpisodesForShow(tvShowId)
    }
}
