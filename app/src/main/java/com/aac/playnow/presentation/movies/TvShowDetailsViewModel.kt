package com.aac.playnow.presentation.movies

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.TvShow
import com.aac.playnow.domain.repository.TvShowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
sealed interface TvShowDetailsUiState {
    data object Loading : TvShowDetailsUiState
    data class Success(
        val tvShow: TvShow,
        val selectedSeasonNumber: Int = 1,
        val currentSeason: Season? = null,
        val isLoadingSeason: Boolean = false
    ) : TvShowDetailsUiState
    data class Error(val message: String) : TvShowDetailsUiState
}

@HiltViewModel
class TvShowDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TvShowRepository
) : ViewModel() {

    private val tvShowId: String = checkNotNull(savedStateHandle["tvShowId"])

    private val selectedSeasonNumber = MutableStateFlow(1)
    private val currentSeason = MutableStateFlow<Season?>(null)
    private val isLoadingSeason = MutableStateFlow(false)
    private val tvShow = MutableStateFlow<TvShow?>(null)
    private val isInitialLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TvShowDetailsUiState> = combine(
        tvShow,
        selectedSeasonNumber,
        currentSeason,
        isLoadingSeason,
        isInitialLoading,
        error
    ) { flows ->
        @Suppress("UNCHECKED_CAST")
        val show = flows[0] as TvShow?
        val seasonNum = flows[1] as Int
        @Suppress("UNCHECKED_CAST")
        val seasonObj = flows[2] as Season?
        val loadingSeason = flows[3] as Boolean
        val initialLoading = flows[4] as Boolean
        val errMessage = flows[5] as String?

        when {
            initialLoading -> TvShowDetailsUiState.Loading
            errMessage != null -> TvShowDetailsUiState.Error(errMessage)
            show != null -> TvShowDetailsUiState.Success(
                tvShow = show,
                selectedSeasonNumber = seasonNum,
                currentSeason = seasonObj,
                isLoadingSeason = loadingSeason
            )
            else -> TvShowDetailsUiState.Error("TV Show not found")
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TvShowDetailsUiState.Loading
    )

    init {
        loadTvShowDetails()
    }

    private fun loadTvShowDetails() {
        viewModelScope.launch {
            isInitialLoading.value = true
            error.value = null
            val details = repository.fetchTvShowDetails(tvShowId) ?: repository.getTvShow(tvShowId).firstOrNull()

            if (details != null) {
                tvShow.value = details
                isInitialLoading.value = false
                selectSeason(1)
            } else {
                error.value = "TV Show details not available"
                isInitialLoading.value = false
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        selectedSeasonNumber.value = seasonNumber
        viewModelScope.launch {
            isLoadingSeason.value = true
            val season = repository.fetchSeasonDetails(tvShowId, seasonNumber)
            currentSeason.value = season
            isLoadingSeason.value = false
        }
    }
}