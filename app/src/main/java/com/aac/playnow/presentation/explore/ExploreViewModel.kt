package com.aac.playnow.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.usecase.SearchAllMediaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val searchAllMedia: SearchAllMediaUseCase
) : ViewModel() {

    private val query =
        savedStateHandle.getStateFlow("explore_query", "")

    private val results = query
        .debounce(350.milliseconds)
        .flatMapLatest { searchQuery ->

            searchAllMedia(searchQuery)
                .map { resultList ->
                    ExploreUiState(
                        results = resultList
                    )
                }
                .onStart {
                    emit(
                        ExploreUiState(isLoading = true)
                    )
                }
                .catch { exception ->

                    if (exception is CancellationException) {
                        throw exception
                    }

                    emit(
                        ExploreUiState(
                            errorMessage = formatNetworkErrorMessage(exception)
                        )
                    )
                }
        }

    val uiState: StateFlow<ExploreUiState> =
        combine(query, results) { currentQuery, resultState ->
            resultState.copy(query = currentQuery)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExploreUiState(
                query = query.value,
                isLoading = true
            )
        )

    fun onQueryChanged(value: String) {
        savedStateHandle["explore_query"] = value
    }

    private fun formatNetworkErrorMessage(exception: Throwable): String {
        val msg = exception.message ?: ""
        return if (exception is IOException ||
            msg.contains("Unable to resolve host", ignoreCase = true) ||
            msg.contains("Failed to connect", ignoreCase = true) ||
            msg.contains("timeout", ignoreCase = true) ||
            msg.contains("No address associated with hostname", ignoreCase = true)
        ) {
            "Network unavailable. Displaying cached media."
        } else {
            "Search error: ${exception.localizedMessage ?: "Unable to search media"}"
        }
    }
}