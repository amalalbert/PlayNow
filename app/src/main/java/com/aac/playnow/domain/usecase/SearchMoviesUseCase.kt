package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(query: String): Flow<List<Movie>> {

        val normalizedQuery = query.trim()

        return if (normalizedQuery.isBlank()) {
            repository.observeMovies()
        } else {
            repository.searchMovies(normalizedQuery)
        }
    }
}