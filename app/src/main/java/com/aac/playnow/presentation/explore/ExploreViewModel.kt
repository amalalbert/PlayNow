package com.aac.playnow.presentation.explore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.usecase.SearchAllMediaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val searchAllMedia: SearchAllMediaUseCase
) : ViewModel() {

    private val query =
        savedStateHandle.getStateFlow("explore_query", "")

    private val loading = MutableStateFlow(false)

    private val errorMessage =
        MutableStateFlow<String?>(null)

    @OptIn(FlowPreview::class)
    private val results = query.flatMapLatest { searchQuery ->

        if (searchQuery.isBlank()) {
            searchAllMedia(searchQuery)
        } else {
            flow {
                loading.value = true
                errorMessage.value = null

                // Debounce inside flatMapLatest.
                // A new query immediately cancels this operation.
                delay(350.milliseconds)

                emitAll(searchAllMedia(searchQuery))
            }
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    errorMessage.value = formatNetworkErrorMessage(exception)
                    emit(emptyList())
                }
                .onCompletion { cause ->
                    // Only reset loading after normal completion.
                    // Don't reset it when a newer query cancels this one.
                    if (cause == null) {
                        loading.value = false
                    }
                }
        }
    }

    val uiState: StateFlow<ExploreUiState> =
        combine(
            results,
            query,
            loading,
            errorMessage
        ) { resultList, currentQuery, isLoadingState, error ->

            ExploreUiState(
                results = resultList,
                query = currentQuery,
                isLoading = isLoadingState,
                errorMessage = error
            )
        }
            .catch { exception ->
                if (exception is CancellationException) {
                    throw exception
                }

                emit(
                    ExploreUiState(
                        query = query.value,
                        errorMessage = formatNetworkErrorMessage(exception)
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ExploreUiState()
            )

    fun onQueryChanged(value: String) {
        savedStateHandle["explore_query"] = value
    }

    fun dismissError() {
        errorMessage.value = null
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
