package com.aac.playnow.data.mapper

import com.aac.playnow.data.model.MovieDto
import com.aac.playnow.data.model.MovieEntity
import com.aac.playnow.domain.model.Movie

// TMDB DTO -> Domain
fun MovieDto.toDomain(): Movie {

    return Movie(
        id = id.toString(),
        title = title,
        description = overview.orEmpty(),
        durationMinutes = 0,
        posterPath = posterPath
    )
}

// Domain -> Room Entity
fun Movie.toEntity(): MovieEntity {

    return MovieEntity(
        movieId = id,
        movieName = title,
        movieDescription = description,
        duration = durationMinutes,
        lastUpdated = System.currentTimeMillis(),
        posterPath = posterPath
    )
}

// Room Entity -> Domain
fun MovieEntity.toDomain(): Movie {

    return Movie(
        id = movieId,
        title = movieName,
        description = movieDescription,
        durationMinutes = duration,
        posterPath = posterPath
    )
}