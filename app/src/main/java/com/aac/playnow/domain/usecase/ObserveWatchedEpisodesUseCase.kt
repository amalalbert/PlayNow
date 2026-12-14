package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.domain.repository.WatchedMediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWatchedEpisodesUseCase @Inject constructor(
    private val repository: WatchedMediaRepository
) {
    operator fun invoke(tvShowId: String): Flow<List<WatchedEpisode>> {
        return repository.observeWatchedEpisodes(tvShowId)
    }
}
