package com.aac.playnow.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aac.playnow.data.model.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    @Query("SELECT * FROM movies ORDER BY movieName ASC")
    fun observeMovies(): Flow<List<MovieEntity>>

    @Query (
        """
            SELECT * FROM movies
            WHERE movieName LIKE '%' || :query || '%'
            ORDER BY movieName ASC
        """
    )
    fun searchMovies(
        query: String
    ): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies where movieId = :movieId LIMIT 1")
    fun getMovie(movieId: String): Flow<MovieEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovies(
        movies: List<MovieEntity>
    )

    @Query("DELETE FROM movies")
    suspend fun clearMovies()

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun getMovieCount(): Int
}