package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.WatchedEpisodeEntity
import com.aac.playnow.data.model.WatchedMediaEntity
import kotlinx.coroutines.flow.Flow

interface WatchedMediaLocalDataSource {
    fun isWatched(mediaId: String, mediaType: String): Flow<Boolean>

    fun observeWatchStatus(mediaId: String, mediaType: String): Flow<String?>

    fun observeWatchedMedia(): Flow<List<WatchedMediaEntity>>

    suspend fun markAsWatched(item: WatchedMediaEntity)

    suspend fun unmarkAsWatched(mediaId: String, mediaType: String)

    fun observeWatchedEpisodes(tvShowId: String): Flow<List<WatchedEpisodeEntity>>

    suspend fun upsertWatchedEpisode(episode: WatchedEpisodeEntity)

    suspend fun upsertWatchedEpisodes(episodes: List<WatchedEpisodeEntity>)

    suspend fun deleteWatchedEpisode(tvShowId: String, seasonNumber: Int, episodeId: String)

    suspend fun deleteAllEpisodesForShow(tvShowId: String)
}
