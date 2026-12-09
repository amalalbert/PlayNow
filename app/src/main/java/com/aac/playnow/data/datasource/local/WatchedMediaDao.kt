package com.aac.playnow.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aac.playnow.data.model.WatchedMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedMediaDao {
    @Query("SELECT EXISTS(SELECT 1 FROM watched_media WHERE mediaId = :mediaId AND mediaType = :mediaType)")
    fun isWatched(mediaId: String, mediaType: String): Flow<Boolean>

    @Query("SELECT * FROM watched_media ORDER BY watchedAtTimestamp DESC")
    fun observeWatchedMedia(): Flow<List<WatchedMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markAsWatched(item: WatchedMediaEntity)

    @Query("DELETE FROM watched_media WHERE mediaId = :mediaId AND mediaType = :mediaType")
    suspend fun unmarkAsWatched(mediaId: String, mediaType: String)
}