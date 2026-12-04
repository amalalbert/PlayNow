package com.aac.playnow.data.mapper

import com.aac.playnow.data.model.EpisodeDto
import com.aac.playnow.data.model.SeasonDto
import com.aac.playnow.data.model.TvShowDto
import com.aac.playnow.data.model.TvShowEntity
import com.aac.playnow.domain.model.Episode
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.TvShow

fun TvShowDto.toDomain(): TvShow {
    return TvShow(
        id = id.toString(),
        title = name,
        description = overview.orEmpty(),
        posterPath = posterPath,
        numberOfSeasons = numberOfSeasons ?: seasons?.size ?: 1,
        seasons = seasons?.map { it.toDomain() } ?: emptyList()
    )
}

fun SeasonDto.toDomain(): Season {
    return Season(
        id = id.toString(),
        seasonNumber = seasonNumber,
        name = name.ifBlank { "Season $seasonNumber" },
        overview = overview,
        episodeCount = episodeCount ?: episodes?.size ?: 0,
        episodes = episodes?.map { it.toDomain() } ?: emptyList()
    )
}

fun EpisodeDto.toDomain(): Episode {
    return Episode(
        id = id.toString(),
        episodeNumber = episodeNumber,
        seasonNumber = seasonNumber,
        title = name.ifBlank { "Episode $episodeNumber" },
        overview = overview,
        durationMinutes = runtime ?: 0,
        stillPath = stillPath
    )
}

fun TvShow.toEntity(): TvShowEntity {
    return TvShowEntity(
        id = id,
        title = title,
        description = description,
        posterPath = posterPath,
        numberOfSeasons = numberOfSeasons
    )
}

fun TvShowEntity.toDomain(): TvShow {
    return TvShow(
        id = id,
        title = title,
        description = description,
        posterPath = posterPath,
        numberOfSeasons = numberOfSeasons
    )
}