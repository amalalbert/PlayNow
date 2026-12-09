package com.aac.playnow.data.mapper

import com.aac.playnow.data.model.WatchedMediaDto
import com.aac.playnow.data.model.WatchedMediaEntity
import com.aac.playnow.domain.model.MediaType
import com.aac.playnow.domain.model.WatchedMedia

fun WatchedMediaDto.toDomain(): WatchedMedia {
    return WatchedMedia(
        mediaId = mediaId,
        mediaType = MediaType.valueOf(mediaType),
        title = title,
        posterPath = posterPath,
        watchedAtTimestamp = watchedAtTimestamp
    )
}

fun WatchedMediaEntity.toDomain(): WatchedMedia {
    return WatchedMedia(
        mediaId = mediaId,
        mediaType = MediaType.valueOf(mediaType),
        title = title,
        posterPath = posterPath,
        watchedAtTimestamp = watchedAtTimestamp
    )
}

fun WatchedMedia.toEntity(): WatchedMediaEntity {
    return WatchedMediaEntity(
        mediaId = mediaId,
        mediaType = mediaType.name,
        title = title,
        posterPath = posterPath,
        watchedAtTimestamp = watchedAtTimestamp
    )
}
