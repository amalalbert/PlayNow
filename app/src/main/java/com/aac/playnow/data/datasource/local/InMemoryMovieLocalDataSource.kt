package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.MovieEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class InMemoryMovieLocalDataSource @Inject constructor() : MovieLocalDataSource {

    private val mutex = Mutex()
    private val movieStorage = linkedMapOf<String, MovieEntity>()
    private val moviesFlow = MutableStateFlow<List<MovieEntity>>(emptyList())

    override fun observeMovies(): Flow<List<MovieEntity>> {
        return moviesFlow
    }

    override fun searchMovies(query: String): Flow<List<MovieEntity>> {
        return moviesFlow.map { movies ->
            movies.filter { movie ->
                movie.movieName.contains(query, ignoreCase = true) ||
                        movie.movieDescription.contains(query, ignoreCase = true)
            }
        }
    }

    override fun getMovie(movieId: String): Flow<MovieEntity?> {
        return moviesFlow.map { movies ->
            movies.firstOrNull { it.movieId == movieId }
        }
    }

    override suspend fun getMovieCount(): Int {
        return mutex.withLock { movieStorage.size }
    }

    override suspend fun replaceMovies(movies: List<MovieEntity>) {
        mutex.withLock {
            movieStorage.clear()
            movies.forEach { movie ->
                movieStorage[movie.movieId] = movie
            }
            moviesFlow.value = movieStorage.values.toList()
        }
    }

    override suspend fun upsertMovies(movies: List<MovieEntity>) {
        mutex.withLock {
            movies.forEach { movie ->
                movieStorage[movie.movieId] = movie
            }
            moviesFlow.value = movieStorage.values.toList()
        }
    }
}