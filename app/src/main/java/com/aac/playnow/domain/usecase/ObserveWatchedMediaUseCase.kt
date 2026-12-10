package com.aac.playnow.domain.usecase

import com.aac.playnow.domain.model.WatchedMedia
import com.aac.playnow.domain.repository.WatchedMediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWatchedMediaUseCase @Inject constructor(
    private val repository: WatchedMediaRepository
) {
    operator fun invoke(): Flow<List<WatchedMedia>> {
        return repository.observeWatchedMedia()
    }
}
