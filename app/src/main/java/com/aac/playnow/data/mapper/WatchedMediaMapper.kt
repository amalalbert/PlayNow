package com.aac.playnow.data.mapper

import com.aac.playnow.data.model.WatchedEpisodeEntity
import com.aac.playnow.data.model.WatchedMediaDto
import com.aac.playnow.data.model.WatchedMediaEntity
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.domain.model.WatchStatus
import com.aac.playnow.domain.model.WatchedEpisode
import com.aac.playnow.domain.model.WatchedMedia

fun WatchedMediaDto.toDomain(): WatchedMedia {
    return WatchedMedia(
        mediaId = mediaId,
        mediaType = MediaType.valueOf(mediaType),
        title = title,
        posterPath = posterPath,
        status = WatchStatus.COMPLETED,
        watchedAtTimestamp = watchedAtTimestamp
    )
}

fun WatchedMediaEntity.toDomain(): WatchedMedia {
    return WatchedMedia(
        mediaId = mediaId,
        mediaType = MediaType.valueOf(mediaType),
        title = title,
        posterPath = posterPath,
        status = try { WatchStatus.valueOf(status) } catch (_: Exception) { WatchStatus.COMPLETED },
        watchedAtTimestamp = watchedAtTimestamp
    )
}

fun WatchedMedia.toEntity(): WatchedMediaEntity {
    return WatchedMediaEntity(
        mediaId = mediaId,
        mediaType = mediaType.name,
        title = title,
        posterPath = posterPath,
        status = status.name,
        watchedAtTimestamp = watchedAtTimestamp
    )
}

fun WatchedEpisodeEntity.toDomain(): WatchedEpisode {
    return WatchedEpisode(
        tvShowId = tvShowId,
        seasonNumber = seasonNumber,
        episodeId = episodeId,
        episodeNumber = episodeNumber,
        isCompleted = isCompleted
    )
}

fun WatchedEpisode.toEntity(): WatchedEpisodeEntity {
    return WatchedEpisodeEntity(
        tvShowId = tvShowId,
        seasonNumber = seasonNumber,
        episodeId = episodeId,
        episodeNumber = episodeNumber,
        isCompleted = isCompleted
    )
}
