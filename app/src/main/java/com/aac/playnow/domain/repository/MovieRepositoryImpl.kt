package com.aac.playnow.domain.repository

import android.util.Log
import com.aac.playnow.data.datasource.local.MovieLocalDataSource
import com.aac.playnow.data.datasource.remote.MovieRemoteDataSource
import com.aac.playnow.data.mapper.selectTrailer
import com.aac.playnow.data.mapper.toDomain
import com.aac.playnow.data.mapper.toEntity
import com.aac.playnow.domain.model.Credits
import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.model.Trailer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val remoteDataSource: MovieRemoteDataSource,
    private val localDataSource: MovieLocalDataSource
) : MovieRepository {

    override fun observeMovies(): Flow<List<Movie>> {
        return localDataSource
            .observeMovies()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    override fun searchMovies(
        query: String
    ): Flow<List<Movie>> = flow {

        if (query.isBlank()) {
            emitAll(observeMovies())
            return@flow
        }

        // First show locally cached results.
        val cachedMovies = localDataSource
            .searchMovies(query)
            .first()
            .map { it.toDomain() }

        emit(cachedMovies)

        // Then get fresh results from TMDB if network is available.
        try {
            val remoteMovies = remoteDataSource
                .searchMovies(query)
                .map { it.toDomain() }

            // Cache search results without deleting popular movies.
            localDataSource.upsertMovies(
                remoteMovies.map { it.toEntity() }
            )

            emit(remoteMovies)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Network search movies failed: ${exception.message}")
        }
    }

    override fun getMovie(movieId: String): Flow<Movie?> = flow {
        val numericId = movieId.toIntOrNull()

        val localEntity = localDataSource.getMovie(movieId).first()
        if (localEntity != null) {
            emit(localEntity.toDomain())
        }

        if (numericId != null) {
            try {
                val remoteDto = remoteDataSource.fetchMovieDetails(numericId)
                val domainMovie = remoteDto.toDomain()
                localDataSource.upsertMovies(listOf(domainMovie.toEntity()))
                emit(domainMovie)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("::PlayNow::", "Error fetching movie details for $movieId: ${exception.message}")
                if (localEntity == null) {
                    emit(null)
                }
            }
        } else if (localEntity == null) {
            emit(null)
        }
    }

    override suspend fun refreshMovies() {
        try {
            val remoteMovies = remoteDataSource.fetchMovies()

            if (remoteMovies.isEmpty()) {
                return
            }

            val entities = remoteMovies
                .map { it.toDomain() }
                .map { it.toEntity() }

            localDataSource.replaceMovies(entities)

        } catch (exception: CancellationException) {
            throw exception
        }
    }

    override suspend fun fetchTrailer(
        movieId: String
    ): Trailer? {

        val numericId = movieId.toIntOrNull() ?: return null

        return try {
            remoteDataSource
                .fetchMovieVideos(numericId)
                .selectTrailer()

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception:${exception.cause}:${exception.message} ")
            null
        }
    }

    override suspend fun fetchCredits(movieId: String): Credits? {
        val numericId = movieId.toIntOrNull() ?: return null

        return try {
            remoteDataSource
                .fetchMovieCredits(numericId)
                .toDomain()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception fetching credits: ${exception.message}")
            null
        }
    }

    override suspend fun fetchRecommendations(movieId: String): List<Movie> {
        val numericId = movieId.toIntOrNull() ?: return emptyList()
        return try {
            remoteDataSource
                .fetchMovieRecommendations(numericId)
                .map { it.toDomain() }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception fetching movie recommendations: ${exception.message}")
            emptyList()
        }
    }
}
