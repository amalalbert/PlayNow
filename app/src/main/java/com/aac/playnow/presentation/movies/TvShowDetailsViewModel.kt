package com.aac.playnow.presentation.movies

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.TvShow
import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.TvShowRepository
import com.aac.playnow.domain.usecase.ObserveWatchedStatusUseCase
import com.aac.playnow.domain.usecase.ToggleWatchedMediaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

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
    private val repository: TvShowRepository,
    observeWatchedStatus: ObserveWatchedStatusUseCase,
    private val toggleWatchedMedia: ToggleWatchedMediaUseCase
) : ViewModel() {

    private val tvShowId: String = checkNotNull(savedStateHandle["tvShowId"])

    val isWatched: StateFlow<Boolean> =
        observeWatchedStatus(tvShowId, MediaType.TV_SHOW.name)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = false
            )

    private val selectedSeasonNumber = MutableStateFlow(1)
    private val currentSeason = MutableStateFlow<Season?>(null)
    private val isLoadingSeason = MutableStateFlow(false)
    private val tvShow = MutableStateFlow<TvShow?>(null)
    private val isInitialLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    private val _trailerState =
        MutableStateFlow<TrailerUiState>(TrailerUiState.Loading)

    val trailerState: StateFlow<TrailerUiState> =
        _trailerState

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
        loadTrailer()
    }

    fun toggleWatched() {
        val currentShow = (uiState.value as? TvShowDetailsUiState.Success)?.tvShow ?: return
        viewModelScope.launch {
            val item = WatchedMedia(
                mediaId = currentShow.id,
                mediaType = MediaType.TV_SHOW,
                title = currentShow.title,
                posterPath = currentShow.posterPath
            )
            toggleWatchedMedia(item, isWatched.value)
        }
    }

    private fun loadTvShowDetails() {
        viewModelScope.launch {
            isInitialLoading.value = true
            error.value = null
            val details = repository.fetchTvShowDetails(tvShowId) ?: repository.getTvShow(tvShowId)
                .firstOrNull()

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

    private fun loadTrailer() {
        viewModelScope.launch {
            _trailerState.value = try {
                TrailerUiState.Ready(
                    repository.fetchTrailer(tvShowId)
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
