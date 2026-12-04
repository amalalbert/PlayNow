package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.MovieEntity
import kotlinx.coroutines.flow.Flow

interface MovieLocalDataSource {

    fun observeMovies(): Flow<List<MovieEntity>>

    fun searchMovies(query: String): Flow<List<MovieEntity>>

    fun getMovie(movieId: String): Flow<MovieEntity?>

    suspend fun getMovieCount(): Int

    suspend fun replaceMovies(movies: List<MovieEntity>)

    suspend fun upsertMovies(movies: List<MovieEntity>)
}