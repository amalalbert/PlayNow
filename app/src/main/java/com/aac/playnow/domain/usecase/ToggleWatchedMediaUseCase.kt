package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.WatchedMediaRepository
import javax.inject.Inject

class ToggleWatchedMediaUseCase @Inject constructor(
    private val repository: WatchedMediaRepository
) {
    suspend operator fun invoke(item: WatchedMedia, isCurrentlyWatched: Boolean) {
        if (isCurrentlyWatched) {
            repository.unmarkAsWatched(item.mediaId, item.mediaType.name)
        } else {
            repository.markAsWatched(item)
        }
    }
}
