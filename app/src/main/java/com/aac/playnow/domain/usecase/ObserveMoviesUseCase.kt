package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(): Flow<List<Movie>> {
        return repository.observeMovies()
    }
}