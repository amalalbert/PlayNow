package com.aac.playnow.data.mapper

import com.aac.playnow.data.model.TmdbVideoDto
import com.aac.playnow.domain.model.Trailer

fun TmdbVideoDto.toDomain(): Trailer {
    return Trailer(
        id = id,
        name = name,
        videoKey = key,
        site = site,
        type = type,
        official = official,
        publishedAt = publishedAt
    )
}

fun List<TmdbVideoDto>.selectTrailer(): Trailer? {

    return filter {
        it.site.equals("YouTube", ignoreCase = true) &&
                it.key.isNotBlank()
    }
        .sortedWith(
            compareByDescending<TmdbVideoDto> {
                it.official && it.type.equals("Trailer", true)
            }
                .thenByDescending {
                    it.type.equals("Trailer", true)
                }
                .thenByDescending {
                    it.official
                }
                .thenByDescending {
                    it.publishedAt.orEmpty()
                }
        )
        .firstOrNull()
        ?.toDomain()
}