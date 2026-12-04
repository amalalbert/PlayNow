package com.aac.playnow.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDto(
    val id: Int,

    val title: String,

    val overview: String? = null,

    @SerialName("poster_path")
    val posterPath: String? = null,

    @SerialName("backdrop_path")
    val backdropPath: String? = null,

    @SerialName("release_date")
    val releaseDate: String? = null,

    @SerialName("vote_average")
    val voteAverage: Double? = null
)

@Serializable
data class TmdbMovieResponseDto(
    val page: Int = 1,

    val results: List<MovieDto> = emptyList(),

    @SerialName("total_pages")
    val totalPages: Int = 1,

    @SerialName("total_results")
    val totalResults: Int = 0
)