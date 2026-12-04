package com.aac.playnow.presentation.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.usecase.RefreshMoviesUseCase
import com.aac.playnow.domain.usecase.SearchMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MovieViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val searchMovies: SearchMoviesUseCase,
    private val refreshMoviesUseCase: RefreshMoviesUseCase
) : ViewModel() {

    private val query =
        savedStateHandle.getStateFlow("search_query", "")

    private val refreshing = MutableStateFlow(false)

    private val errorMessage =
        MutableStateFlow<String?>(null)

    private val movies = query.flatMapLatest { searchQuery ->
        searchMovies(searchQuery)
    }

    val uiState: StateFlow<MovieUiState> =
        combine(
            movies,
            query,
            refreshing,
            errorMessage
        ) { movieList, searchQuery, isRefreshing, error ->

            MovieUiState(
                movies = movieList,
                query = searchQuery,
                isRefreshing = isRefreshing,
                errorMessage = error
            )
        }
            .catch { exception ->
                if (exception is CancellationException) {
                    throw exception
                }

                emit(
                    MovieUiState(
                        query = query.value,
                        errorMessage = exception.message
                            ?: "Unable to read movies from storage"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MovieUiState()
            )

    init {
        refreshMovies()
    }

    fun onSearchQueryChanged(value: String) {
        savedStateHandle["search_query"] = value
    }

    fun refreshMovies() {
        viewModelScope.launch {
            refreshing.value = true
            errorMessage.value = null

            try {
                refreshMoviesUseCase()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage.value =
                    "Refresh failed: ${exception.message ?: "Unknown error"}"
            } finally {
                refreshing.value = false
            }
        }
    }
}