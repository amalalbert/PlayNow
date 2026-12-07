package com.aac.playnow.domain.model

data class Trailer(
    val id: String,
    val name: String,
    val videoKey: String,
    val site: String,
    val type: String,
    val official: Boolean,
    val publishedAt: String?
)