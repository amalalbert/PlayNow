package com.aac.playnow.presentation.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.repository.TvShowRepository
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
class TvShowViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: TvShowRepository
) : ViewModel() {

    private val query = savedStateHandle.getStateFlow("search_query", "")
    private val refreshing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val tvShows = query.flatMapLatest { searchQuery ->
        if (searchQuery.isBlank()) {
            repository.observeTvShows()
        } else {
            repository.searchTvShows(searchQuery)
        }
    }

    val uiState: StateFlow<TvShowUiState> = combine(
        tvShows,
        query,
        refreshing,
        errorMessage
    ) { showList, searchQuery, isRefreshing, error ->
        TvShowUiState(
            tvShows = showList,
            query = searchQuery,
            isRefreshing = isRefreshing,
            errorMessage = error
        )
    }
        .catch { exception ->
            if (exception is CancellationException) throw exception
            emit(
                TvShowUiState(
                    query = query.value,
                    errorMessage = exception.message ?: "Unable to load TV shows"
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TvShowUiState()
        )

    init {
        refreshTvShows()
    }

    fun onSearchQueryChanged(value: String) {
        savedStateHandle["search_query"] = value
    }

    fun refreshTvShows() {
        viewModelScope.launch {
            refreshing.value = true
            errorMessage.value = null
            try {
                repository.refreshTvShows()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage.value = "Refresh failed: ${exception.message ?: "Unknown error"}"
            } finally {
                refreshing.value = false
            }
        }
    }
}