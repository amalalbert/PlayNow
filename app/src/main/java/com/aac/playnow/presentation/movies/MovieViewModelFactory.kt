package com.aac.playnow.presentation.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.MovieRepository
import com.aac.playnow.domain.repository.WatchedMediaRepository
import com.aac.playnow.domain.usecase.ObserveWatchedMediaUseCase
import com.aac.playnow.domain.usecase.RefreshMoviesUseCase
import com.aac.playnow.domain.usecase.SearchMoviesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class MovieViewModelFactory(
    private val repository: MovieRepository,
    private val watchedMediaRepository: WatchedMediaRepository? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
            val watchedUseCase = watchedMediaRepository?.let { ObserveWatchedMediaUseCase(it) }
                ?: ObserveWatchedMediaUseCase(DummyWatchedMediaRepository())
            return MovieViewModel(
                SavedStateHandle(),
                SearchMoviesUseCase(repository),
                RefreshMoviesUseCase(repository),
                watchedUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

private class DummyWatchedMediaRepository : WatchedMediaRepository {
    override fun isWatched(mediaId: String, mediaType: String): Flow<Boolean> = flowOf(false)
    override fun observeWatchStatus(mediaId: String, mediaType: String): Flow<WatchStatus> = flowOf(WatchStatus.NOT_WATCHED)
    override fun observeWatchedMedia(): Flow<List<WatchedMedia>> = flowOf(emptyList())
    override suspend fun markAsWatched(item: WatchedMedia) {}
    override suspend fun setWatchStatus(item: WatchedMedia, status: WatchStatus) {}
    override suspend fun unmarkAsWatched(mediaId: String, mediaType: String) {}
    override fun observeWatchedEpisodes(tvShowId: String): Flow<List<WatchedEpisode>> = flowOf(emptyList())
    override suspend fun toggleWatchedEpisode(episode: WatchedEpisode) {}
    override suspend fun markAllEpisodesCompleted(tvShowId: String, episodes: List<WatchedEpisode>) {}
    override suspend fun clearAllEpisodesForShow(tvShowId: String) {}
}
