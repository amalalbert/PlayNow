package com.aac.playnow.domain.model

data class Movie(
    val id: String,
    val title: String,
    val description: String,
    val durationMinutes: Int,
    val posterPath: String? = null
)