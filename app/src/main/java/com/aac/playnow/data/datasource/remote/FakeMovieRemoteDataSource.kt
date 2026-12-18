package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.MovieDto
import com.aac.playnow.data.model.TmdbVideoDto
import kotlinx.coroutines.delay
import java.io.IOException
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class FakeMovieRemoteDataSource @Inject constructor() : MovieRemoteDataSource {

    private val remoteMovies = listOf(
        MovieDto(
            id = 1,
            title = "Interstellar",
            overview = "A journey beyond the stars."
        ),
        MovieDto(
            id = 2,
            title = "Inception",
            overview = "A dream within a dream."
        ),
        MovieDto(
            id = 3,
            title = "The Dark Knight",
            overview = "A city needs a hero."
        ),
        MovieDto(
            id = 4,
            title = "The Matrix",
            overview = "Reality is not what it seems."
        ),
        MovieDto(
            id = 5,
            title = "Interstellar 2",
            overview = "A fictional sequel for testing."
        )
    )

    override suspend fun fetchMovies(): List<MovieDto> {
        delay(1000.milliseconds)
        return remoteMovies
    }

    override suspend fun searchMovies(
        query: String
    ): List<MovieDto> {
        delay(800.milliseconds)

        if (query.equals("error", ignoreCase = true)) {
            throw IOException("Remote server unavailable")
        }

        return remoteMovies.filter { movie ->
            movie.title.contains(
                query,
                ignoreCase = true
            ) || movie.overview.orEmpty().contains(
                query,
                ignoreCase = true
            )
        }
    }

    override suspend fun fetchMovieDetails(movieId: Int): MovieDto {
        return remoteMovies.firstOrNull { it.id == movieId } ?: remoteMovies.first()
    }

    override suspend fun fetchMovieVideos(movieId: Int): List<TmdbVideoDto> {
        return emptyList()
    }

    override suspend fun fetchMovieCredits(movieId: Int): CreditsResponseDto {
        return CreditsResponseDto()
    }

    override suspend fun fetchMovieRecommendations(movieId: Int): List<MovieDto> {
        return remoteMovies.shuffled()
    }
}
