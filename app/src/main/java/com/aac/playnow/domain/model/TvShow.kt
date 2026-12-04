package com.aac.playnow.domain.model

data class TvShow(
    val id: String,
    val title: String,
    val description: String,
    val posterPath: String? = null,
    val numberOfSeasons: Int = 1,
    val seasons: List<Season> = emptyList()
)

data class Season(
    val id: String,
    val seasonNumber: Int,
    val name: String,
    val overview: String? = null,
    val episodeCount: Int = 0,
    val episodes: List<Episode> = emptyList()
)

data class Episode(
    val id: String,
    val episodeNumber: Int,
    val seasonNumber: Int,
    val title: String,
    val overview: String? = null,
    val durationMinutes: Int = 0,
    val stillPath: String? = null
)