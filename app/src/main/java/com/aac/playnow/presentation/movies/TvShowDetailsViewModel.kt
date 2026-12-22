package com.aac.playnow.presentation.movies

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aac.playnow.domain.model.Episode
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.TvShow
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.TvShowRepository
import com.aac.playnow.domain.repository.WatchedMediaRepository
import com.aac.playnow.domain.usecase.ObserveWatchStatusUseCase
import com.aac.playnow.domain.usecase.ObserveWatchedEpisodesUseCase
import com.aac.playnow.domain.usecase.SetWatchStatusUseCase
import com.aac.playnow.domain.usecase.ToggleWatchedEpisodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
    private val repository: TvShowRepository,
    observeWatchStatusUseCase: ObserveWatchStatusUseCase,
    private val setWatchStatusUseCase: SetWatchStatusUseCase,
    observeWatchedEpisodesUseCase: ObserveWatchedEpisodesUseCase,
    private val toggleWatchedEpisodeUseCase: ToggleWatchedEpisodeUseCase,
    private val watchedMediaRepository: WatchedMediaRepository
) : ViewModel() {

    private val tvShowId: String = checkNotNull(savedStateHandle["tvShowId"])

    val watchStatus: StateFlow<WatchStatus> =
        observeWatchStatusUseCase(tvShowId, MediaType.TV_SHOW.name)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = WatchStatus.NOT_WATCHED
            )

    val watchedEpisodes: StateFlow<List<WatchedEpisode>> =
        observeWatchedEpisodesUseCase(tvShowId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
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

    private val _creditsState =
        MutableStateFlow<CreditsUiState>(CreditsUiState.Loading)

    val creditsState: StateFlow<CreditsUiState> =
        _creditsState

    private val _recommendationsState =
        MutableStateFlow<RecommendationsUiState<TvShow>>(RecommendationsUiState.Loading)

    val recommendationsState: StateFlow<RecommendationsUiState<TvShow>> =
        _recommendationsState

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
        loadCredits()
        loadRecommendations()
    }

    fun selectWatchStatus(status: WatchStatus) {
        val currentShow = (uiState.value as? TvShowDetailsUiState.Success)?.tvShow ?: return
        viewModelScope.launch {
            val item = WatchedMedia(
                mediaId = currentShow.id,
                mediaType = MediaType.TV_SHOW,
                title = currentShow.title,
                posterPath = currentShow.posterPath,
                status = status
            )
            setWatchStatusUseCase(item, status)
            if (status == WatchStatus.NOT_WATCHED) {
                watchedMediaRepository.clearAllEpisodesForShow(tvShowId)
            }
        }
    }

    fun markAllEpisodesAndShowCompleted() {
        val currentShow = (uiState.value as? TvShowDetailsUiState.Success)?.tvShow ?: return
        viewModelScope.launch {
            // 1. Instantly set watch status to COMPLETED (0ms delay) so UI and Confetti update immediately!
            selectWatchStatus(WatchStatus.COMPLETED)

            // 2. Execute parallel background episode sync on Dispatchers.IO
            launch(Dispatchers.IO) {
                val currentSuccessState = uiState.value as? TvShowDetailsUiState.Success
                val knownSeason = currentSuccessState?.currentSeason
                val allEpisodesList = mutableListOf<WatchedEpisode>()

                knownSeason?.episodes?.forEach { ep ->
                    allEpisodesList.add(
                        WatchedEpisode(
                            tvShowId = tvShowId,
                            seasonNumber = knownSeason.seasonNumber,
                            episodeId = ep.id,
                            episodeNumber = ep.episodeNumber,
                            isCompleted = true
                        )
                    )
                }

                val numSeasons = currentShow.numberOfSeasons.coerceAtLeast(1)
                val deferredSeasons = (1..numSeasons).map { seasonNum ->
                    async {
                        if (seasonNum == knownSeason?.seasonNumber) {
                            null
                        } else {
                            try {
                                repository.fetchSeasonDetails(tvShowId, seasonNum)
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }
                }

                deferredSeasons.awaitAll().forEach { season ->
                    season?.episodes?.forEach { ep ->
                        allEpisodesList.add(
                            WatchedEpisode(
                                tvShowId = tvShowId,
                                seasonNumber = season.seasonNumber,
                                episodeId = ep.id,
                                episodeNumber = ep.episodeNumber,
                                isCompleted = true
                            )
                        )
                    }
                }

                if (allEpisodesList.isNotEmpty()) {
                    watchedMediaRepository.markAllEpisodesCompleted(tvShowId, allEpisodesList)
                }
            }
        }
    }

    fun toggleEpisodeCompletion(episode: Episode) {
        val seasonNum = selectedSeasonNumber.value
        val isCurrentlyCompleted = watchedEpisodes.value.any {
            it.seasonNumber == seasonNum && it.episodeId == episode.id && it.isCompleted
        }

        viewModelScope.launch {
            val ep = WatchedEpisode(
                tvShowId = tvShowId,
                seasonNumber = seasonNum,
                episodeId = episode.id,
                episodeNumber = episode.episodeNumber,
                isCompleted = !isCurrentlyCompleted
            )
            toggleWatchedEpisodeUseCase(ep)

            // Recalculate show status based on total episodes watched
            val updatedEpisodes = watchedEpisodes.value.toMutableList()
            if (!isCurrentlyCompleted) {
                updatedEpisodes.add(ep)
            } else {
                updatedEpisodes.removeAll { it.seasonNumber == seasonNum && it.episodeId == episode.id }
            }

            val currentShow = (uiState.value as? TvShowDetailsUiState.Success)?.tvShow
            val totalEpisodes = currentShow?.seasons?.sumOf { it.episodeCount } ?: 0

            val newStatus = when {
                updatedEpisodes.isEmpty() -> WatchStatus.NOT_WATCHED
                totalEpisodes > 0 && updatedEpisodes.size >= totalEpisodes -> WatchStatus.COMPLETED
                else -> WatchStatus.WATCHING
            }

            if (currentShow != null) {
                val item = WatchedMedia(
                    mediaId = currentShow.id,
                    mediaType = MediaType.TV_SHOW,
                    title = currentShow.title,
                    posterPath = currentShow.posterPath,
                    status = newStatus
                )
                setWatchStatusUseCase(item, newStatus)
            }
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

    private fun loadCredits() {
        viewModelScope.launch {
            _creditsState.value = try {
                CreditsUiState.Ready(
                    repository.fetchCredits(tvShowId)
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
                    repository.fetchRecommendations(tvShowId)
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("::PlayNow::", "Exception fetching TV show recommendations: ${exception.message}")
                RecommendationsUiState.Ready(emptyList())
            }
        }
    }
}
