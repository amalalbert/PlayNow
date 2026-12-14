package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.WatchedMediaRepository
import javax.inject.Inject

class SetWatchStatusUseCase @Inject constructor(
    private val repository: WatchedMediaRepository
) {
    suspend operator fun invoke(media: WatchedMedia, status: WatchStatus) {
        repository.setWatchStatus(media, status)
    }
}
