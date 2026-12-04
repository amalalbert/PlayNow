package com.aac.playnow

import com.aac.playnow.data.datasource.local.MovieLocalDataSource
import com.aac.playnow.data.datasource.remote.MovieRemoteDataSource
import com.aac.playnow.data.model.MovieDto
import com.aac.playnow.data.model.MovieEntity
import com.aac.playnow.domain.repository.MovieRepositoryImpl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class MovieRepositoryImplTest {

    private class FakeLocalDataSource : MovieLocalDataSource {
        val movies = mutableListOf<MovieEntity>()
        private val _flow = MutableStateFlow<List<MovieEntity>>(emptyList())

        override fun observeMovies(): Flow<List<MovieEntity>> = _flow

        override fun searchMovies(query: String): Flow<List<MovieEntity>> = _flow

        override fun getMovie(movieId: String): Flow<MovieEntity?> = _flow.map { list ->
            list.firstOrNull { it.movieId == movieId }
        }

        override suspend fun getMovieCount(): Int = movies.size

        override suspend fun replaceMovies(movies: List<MovieEntity>) {
            this.movies.clear()
            this.movies.addAll(movies)
            _flow.value = this.movies.toList()
        }

        override suspend fun upsertMovies(movies: List<MovieEntity>) {
            this.movies.addAll(movies)
            _flow.value = this.movies.toList()
        }
    }

    private class FakeRemoteDataSource(private val result: List<MovieDto>) : MovieRemoteDataSource {
        override suspend fun fetchMovies(): List<MovieDto> = result
        override suspend fun searchMovies(query: String): List<MovieDto> = result
    }

    @Test
    fun refreshMovies_success() {
        runBlocking {
            val fakeRemote = FakeRemoteDataSource(
                listOf(
                    MovieDto(id = 1, title = "Test Movie 1", overview = "Desc 1"),
                    MovieDto(id = 2, title = "Test Movie 2", overview = "Desc 2")
                )
            )
            val fakeLocal = FakeLocalDataSource()
            val repository = MovieRepositoryImpl(fakeRemote, fakeLocal)

            repository.refreshMovies()

            assertEquals(2, fakeLocal.movies.size)
            assertEquals("Test Movie 1", fakeLocal.movies[0].movieName)
        }
    }
}