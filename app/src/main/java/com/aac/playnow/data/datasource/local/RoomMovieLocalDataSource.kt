package com.aac.playnow.data.datasource.local

import androidx.room.withTransaction
import com.aac.playnow.data.model.MovieEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomMovieLocalDataSource @Inject constructor(
    private val dao: MovieDao,
    private val database: PlayNowDatabase
) : MovieLocalDataSource {

    override fun observeMovies(): Flow<List<MovieEntity>> {
        return dao.observeMovies()
    }

    override fun searchMovies(query: String): Flow<List<MovieEntity>> {
        return dao.searchMovies(query)
    }

    override fun getMovie(movieId: String): Flow<MovieEntity?> {
        return dao.getMovie(movieId)
    }

    override suspend fun getMovieCount(): Int {
        return dao.getMovieCount()
    }

    override suspend fun replaceMovies(movies: List<MovieEntity>) {
        database.withTransaction {
            dao.clearMovies()
            dao.upsertMovies(movies)
        }
    }

    override suspend fun upsertMovies(
        movies: List<MovieEntity>
    ) {
        dao.upsertMovies(movies)
    }
}