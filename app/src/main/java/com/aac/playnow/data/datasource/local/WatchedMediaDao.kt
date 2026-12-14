package com.aac.playnow.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aac.playnow.data.model.WatchedEpisodeEntity
import com.aac.playnow.data.model.WatchedMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedMediaDao {
    @Query("SELECT EXISTS(SELECT 1 FROM watched_media WHERE mediaId = :mediaId AND mediaType = :mediaType)")
    fun isWatched(mediaId: String, mediaType: String): Flow<Boolean>

    @Query("SELECT status FROM watched_media WHERE mediaId = :mediaId AND mediaType = :mediaType LIMIT 1")
    fun observeWatchStatus(mediaId: String, mediaType: String): Flow<String?>

    @Query("SELECT * FROM watched_media WHERE status != 'NOT_WATCHED' ORDER BY watchedAtTimestamp DESC")
    fun observeWatchedMedia(): Flow<List<WatchedMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markAsWatched(item: WatchedMediaEntity)

    @Query("DELETE FROM watched_media WHERE mediaId = :mediaId AND mediaType = :mediaType")
    suspend fun unmarkAsWatched(mediaId: String, mediaType: String)

    // Episode Level Tracking
    @Query("SELECT * FROM watched_episodes WHERE tvShowId = :tvShowId")
    fun observeWatchedEpisodes(tvShowId: String): Flow<List<WatchedEpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchedEpisode(episode: WatchedEpisodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchedEpisodes(episodes: List<WatchedEpisodeEntity>)

    @Query("DELETE FROM watched_episodes WHERE tvShowId = :tvShowId AND seasonNumber = :seasonNumber AND episodeId = :episodeId")
    suspend fun deleteWatchedEpisode(tvShowId: String, seasonNumber: Int, episodeId: String)

    @Query("DELETE FROM watched_episodes WHERE tvShowId = :tvShowId")
    suspend fun deleteAllEpisodesForShow(tvShowId: String)
}
