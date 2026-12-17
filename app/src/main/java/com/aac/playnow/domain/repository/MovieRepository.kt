package com.aac.playnow.domain.repository

import com.aac.playnow.domain.model.Credits
import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.model.Trailer
import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    fun observeMovies(): Flow<List<Movie>>

    fun searchMovies(query: String): Flow<List<Movie>>

    fun getMovie(movieId: String): Flow<Movie?>

    suspend fun refreshMovies()
    suspend fun fetchTrailer(movieId: String): Trailer?
    suspend fun fetchCredits(movieId: String): Credits?
    suspend fun fetchRecommendations(movieId: String): List<Movie>
}
