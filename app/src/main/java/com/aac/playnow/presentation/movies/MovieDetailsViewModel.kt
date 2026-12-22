package com.aac.playnow.presentation.movies

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.MovieRepository
import com.aac.playnow.domain.usecase.ObserveWatchStatusUseCase
import com.aac.playnow.domain.usecase.SetWatchStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
sealed interface MovieDetailsUiState {

    data object Loading : MovieDetailsUiState

    data class Success(
        val movie: Movie
    ) : MovieDetailsUiState

    data class Error(
        val message: String
    ) : MovieDetailsUiState
}

@HiltViewModel
class MovieDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MovieRepository,
    observeWatchStatusUseCase: ObserveWatchStatusUseCase,
    private val setWatchStatusUseCase: SetWatchStatusUseCase
) : ViewModel() {

    private val movieId: String =
        checkNotNull(savedStateHandle["movieId"])

    val watchStatus: StateFlow<WatchStatus> =
        observeWatchStatusUseCase(movieId, MediaType.MOVIE.name)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = WatchStatus.NOT_WATCHED
            )

    val uiState: StateFlow<MovieDetailsUiState> =
        repository.getMovie(movieId)
            .map { movie ->
                if (movie != null) {
                    MovieDetailsUiState.Success(movie)
                } else {
                    MovieDetailsUiState.Error("Movie not found")
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MovieDetailsUiState.Loading
            )

    private val _trailerState =
        MutableStateFlow<TrailerUiState>(TrailerUiState.Loading)

    val trailerState: StateFlow<TrailerUiState> =
        _trailerState

    private val _creditsState =
        MutableStateFlow<CreditsUiState>(CreditsUiState.Loading)

    val creditsState: StateFlow<CreditsUiState> =
        _creditsState

    private val _recommendationsState =
        MutableStateFlow<RecommendationsUiState<Movie>>(RecommendationsUiState.Loading)

    val recommendationsState: StateFlow<RecommendationsUiState<Movie>> =
        _recommendationsState

    init {
        loadTrailer()
        loadCredits()
        loadRecommendations()
    }

    fun selectWatchStatus(status: WatchStatus) {
        val currentMovie = (uiState.value as? MovieDetailsUiState.Success)?.movie ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val item = WatchedMedia(
                mediaId = currentMovie.id,
                mediaType = MediaType.MOVIE,
                title = currentMovie.title,
                posterPath = currentMovie.posterPath,
                status = status
            )
            setWatchStatusUseCase(item, status)
        }
    }

    private fun loadTrailer() {
        viewModelScope.launch {
            _trailerState.value = try {
                TrailerUiState.Ready(
                    repository.fetchTrailer(movieId)
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("::PlayNow::", "Exception:${exception.cause}:${exception.message} ")
                TrailerUiState.Ready(null)
            }
        }
    }

    private fun loadCredits() {
        viewModelScope.launch {
            _creditsState.value = try {
                CreditsUiState.Ready(
                    repository.fetchCredits(movieId)
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("::PlayNow::", "Exception fetching credits: ${exception.message}")
                CreditsUiState.Ready(null)
            }
        }
    }

    private fun loadRecommendations() {
        viewModelScope.launch {
            _recommendationsState.value = try {
                RecommendationsUiState.Ready(
                    repository.fetchRecommendations(movieId)
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("::PlayNow::", "Exception fetching movie recommendations: ${exception.message}")
                RecommendationsUiState.Ready(emptyList())
            }
        }
    }
}
