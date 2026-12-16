package com.aac.playnow.domain.model

data class CastMember(
    val id: String,
    val name: String,
    val character: String,
    val profilePath: String?
)

data class CrewMember(
    val id: String,
    val name: String,
    val job: String,
    val profilePath: String?
)

data class Credits(
    val cast: List<CastMember> = emptyList(),
    val crew: List<CrewMember> = emptyList()
)
