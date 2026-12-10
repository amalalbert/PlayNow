package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.repository.WatchedMediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWatchStatusUseCase @Inject constructor(
    private val repository: WatchedMediaRepository
) {
    operator fun invoke(mediaId: String, mediaType: String): Flow<WatchStatus> {
        return repository.observeWatchStatus(mediaId, mediaType)
    }
}
