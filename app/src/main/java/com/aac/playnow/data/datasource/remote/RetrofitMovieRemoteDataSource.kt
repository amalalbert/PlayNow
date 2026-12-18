package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.MovieDto
import com.aac.playnow.data.model.TmdbVideoDto
import javax.inject.Inject

class RetrofitMovieRemoteDataSource @Inject constructor(
    private val movieApi: MovieApi
) : MovieRemoteDataSource {

    override suspend fun fetchMovies(): List<MovieDto> {
        return movieApi.getMovies().results
    }

    override suspend fun searchMovies(
        query: String
    ): List<MovieDto> {

        if (query.isBlank()) {
            return fetchMovies()
        }

        return movieApi.searchMovies(
            query = query.trim()
        ).results
    }

    override suspend fun fetchMovieDetails(movieId: Int): MovieDto {
        return movieApi.getMovie(movieId)
    }

    override suspend fun fetchMovieVideos(
        movieId: Int
    ): List<TmdbVideoDto> {
        return movieApi.getMovieVideos(movieId).results
    }

    override suspend fun fetchMovieCredits(
        movieId: Int
    ): CreditsResponseDto {
        return movieApi.getMovieCredits(movieId)
    }

    override suspend fun fetchMovieRecommendations(
        movieId: Int
    ): List<MovieDto> {
        return movieApi.getMovieRecommendations(movieId).results
    }
}
