package com.aac.playnow.presentation.movies

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.model.Movie
import com.aac.playnow.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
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
    private val repository: MovieRepository
) : ViewModel() {

    private val movieId: String =
        checkNotNull(savedStateHandle["movieId"])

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

    init {
        loadTrailer()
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
}