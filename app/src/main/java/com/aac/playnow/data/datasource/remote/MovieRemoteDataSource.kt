package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.MovieDto

interface MovieRemoteDataSource {

    suspend fun fetchMovies(): List<MovieDto>

    suspend fun searchMovies(
        query: String
    ): List<MovieDto>
}