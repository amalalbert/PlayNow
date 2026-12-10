package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.domain.repository.WatchedMediaRepository
import javax.inject.Inject

class ToggleWatchedEpisodeUseCase @Inject constructor(
    private val repository: WatchedMediaRepository
) {
    suspend operator fun invoke(episode: WatchedEpisode) {
        repository.toggleWatchedEpisode(episode)
    }
}
