package com.aac.playnow.domain.repository

import com.aac.playnow.domain.model.Movie
import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    fun observeMovies(): Flow<List<Movie>>

    fun searchMovies(query: String): Flow<List<Movie>>

    fun getMovie(movieId: String): Flow<Movie?>

    suspend fun refreshMovies()
}