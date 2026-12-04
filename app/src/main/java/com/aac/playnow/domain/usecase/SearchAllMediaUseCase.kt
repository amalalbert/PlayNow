package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.MediaSearchResult
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.domain.repository.MovieRepository
import com.aac.playnow.domain.repository.TvShowRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class SearchAllMediaUseCase @Inject constructor(
    private val movieRepository: MovieRepository,
    private val tvShowRepository: TvShowRepository
) {

    operator fun invoke(query: String): Flow<List<MediaSearchResult>> {

        val normalizedQuery = query.trim()

        val moviesFlow = if (normalizedQuery.isBlank()) {
            movieRepository.observeMovies()
        } else {
            movieRepository.searchMovies(normalizedQuery)
        }

        val tvShowsFlow = if (normalizedQuery.isBlank()) {
            tvShowRepository.observeTvShows()
        } else {
            tvShowRepository.searchTvShows(normalizedQuery)
        }

        return combine(
            moviesFlow,
            tvShowsFlow
        ) { movies, tvShows ->

            val movieResults = movies.map { movie ->
                MediaSearchResult(
                    id = movie.id,
                    title = movie.title,
                    description = movie.description,
                    posterPath = movie.posterPath,
                    mediaType = MediaType.MOVIE
                )
            }

            val tvResults = tvShows.map { show ->
                MediaSearchResult(
                    id = show.id,
                    title = show.title,
                    description = show.description,
                    posterPath = show.posterPath,
                    mediaType = MediaType.TV_SHOW
                )
            }

            (movieResults + tvResults)
                .distinctBy { it.mediaType to it.id }
                .sortedBy { it.title.lowercase() }
        }
    }
}