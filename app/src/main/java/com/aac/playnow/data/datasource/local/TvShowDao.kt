package com.aac.playnow.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aac.playnow.data.model.TvShowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TvShowDao {

    @Query("SELECT * FROM tv_shows ORDER BY title ASC")
    fun observeTvShows(): Flow<List<TvShowEntity>>

    @Query(
        """
        SELECT * FROM tv_shows 
        WHERE title LIKE '%' || :query || '%' 
        ORDER BY title ASC
        """
    )
    fun searchTvShows(query: String): Flow<List<TvShowEntity>>

    @Query("SELECT * FROM tv_shows WHERE id = :id LIMIT 1")
    fun getTvShow(id: String): Flow<TvShowEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTvShows(shows: List<TvShowEntity>)

    @Query("DELETE FROM tv_shows")
    suspend fun clearTvShows()
}