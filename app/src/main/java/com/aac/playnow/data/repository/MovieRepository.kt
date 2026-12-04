package com.aac.playnow.data.repository

import com.aac.playnow.data.model.Movie


interface MovieRepository {

    suspend fun getMovies(): List<Movie>
    suspend fun searchMovies(query: String): List<Movie>

}