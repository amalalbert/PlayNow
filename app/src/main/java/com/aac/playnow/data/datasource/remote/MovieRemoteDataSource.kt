package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.MovieDto
import com.aac.playnow.data.model.TmdbVideoDto

interface MovieRemoteDataSource {

    suspend fun fetchMovies(): List<MovieDto>

    suspend fun searchMovies(
        query: String
    ): List<MovieDto>

    suspend fun fetchMovieDetails(
        movieId: Int
    ): MovieDto

    suspend fun fetchMovieVideos(
        movieId: Int
    ): List<TmdbVideoDto>

    suspend fun fetchMovieCredits(
        movieId: Int
    ): CreditsResponseDto

    suspend fun fetchMovieRecommendations(
        movieId: Int
    ): List<MovieDto>
}
