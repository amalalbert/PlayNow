package com.aac.playnow.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CastMemberDto(
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("character")
    val character: String? = null,
    @SerialName("profile_path")
    val profilePath: String? = null
)

@Serializable
data class CrewMemberDto(
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("job")
    val job: String? = null,
    @SerialName("department")
    val department: String? = null,
    @SerialName("profile_path")
    val profilePath: String? = null
)

@Serializable
data class CreditsResponseDto(
    @SerialName("id")
    val id: Int? = null,
    @SerialName("cast")
    val cast: List<CastMemberDto> = emptyList(),
    @SerialName("crew")
    val crew: List<CrewMemberDto> = emptyList()
)
