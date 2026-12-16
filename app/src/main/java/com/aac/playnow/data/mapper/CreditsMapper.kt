package com.aac.playnow.data.mapper

import com.aac.playnow.data.model.CastMemberDto
import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.CrewMemberDto
import com.aac.playnow.domain.model.CastMember
import com.aac.playnow.domain.model.Credits
import com.aac.playnow.domain.model.CrewMember

fun CreditsResponseDto.toDomain(): Credits {
    return Credits(
        cast = cast.take(15).map { it.toDomain() },
        crew = crew.filter {
            val j = it.job?.lowercase().orEmpty()
            j.contains("director") || j.contains("writer") || j.contains("producer") || j.contains("creator")
        }.distinctBy { it.id }.take(10).map { it.toDomain() }
    )
}

fun CastMemberDto.toDomain(): CastMember {
    return CastMember(
        id = id.toString(),
        name = name,
        character = character.orEmpty(),
        profilePath = profilePath
    )
}

fun CrewMemberDto.toDomain(): CrewMember {
    return CrewMember(
        id = id.toString(),
        name = name,
        job = job.orEmpty(),
        profilePath = profilePath
    )
}
