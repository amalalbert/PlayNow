package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.EpisodeDto
import com.aac.playnow.data.model.SeasonDto
import com.aac.playnow.data.model.TmdbVideoDto
import com.aac.playnow.data.model.TvShowDto
import javax.inject.Inject

class FakeTvShowRemoteDataSource @Inject constructor() : TvShowRemoteDataSource {

    private val fakeTvShows = listOf(
        TvShowDto(
            id = 100,
            name = "Stranger Things",
            overview = "When a young boy vanishes, a small town uncovers a mystery involving secret experiments and terrifying supernatural forces.",
            numberOfSeasons = 4,
            seasons = listOf(
                SeasonDto(
                    id = 1001,
                    seasonNumber = 1,
                    name = "Season 1",
                    overview = "The disappearance of Will Byers.",
                    episodeCount = 3,
                    episodes = listOf(
                        EpisodeDto(id = 10001, episodeNumber = 1, seasonNumber = 1, name = "Chapter One: The Vanishing of Will Byers", overview = "Will vanishes on his way home from a friend's house.", runtime = 48),
                        EpisodeDto(id = 10002, episodeNumber = 2, seasonNumber = 1, name = "Chapter Two: The Weirdo on Maple Street", overview = "Lucas, Dustin and Mike try to talk to Eleven.", runtime = 55),
                        EpisodeDto(id = 10003, episodeNumber = 3, seasonNumber = 1, name = "Chapter Three: Holly, Jolly", overview = "Nancy searches for Barb and finds out Jonathan is taking pictures.", runtime = 51)
                    )
                ),
                SeasonDto(
                    id = 1002,
                    seasonNumber = 2,
                    name = "Season 2",
                    overview = "It's been a year since Will's return.",
                    episodeCount = 2,
                    episodes = listOf(
                        EpisodeDto(id = 10004, episodeNumber = 1, seasonNumber = 2, name = "Chapter One: MADMAX", overview = "As the town prepares for Halloween, a rival shakes things up.", runtime = 48),
                        EpisodeDto(id = 10005, episodeNumber = 2, seasonNumber = 2, name = "Chapter Two: Trick or Treat, Freak", overview = "Will sees something terrible on Halloween night.", runtime = 56)
                    )
                )
            )
        ),
        TvShowDto(
            id = 200,
            name = "Breaking Bad",
            overview = "A chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing methamphetamine.",
            numberOfSeasons = 5,
            seasons = listOf(
                SeasonDto(
                    id = 2001,
                    seasonNumber = 1,
                    name = "Season 1",
                    overview = "Walter White begins his descent.",
                    episodeCount = 2,
                    episodes = listOf(
                        EpisodeDto(id = 20001, episodeNumber = 1, seasonNumber = 1, name = "Pilot", overview = "Walter White decides to cook meth.", runtime = 58),
                        EpisodeDto(id = 20002, episodeNumber = 2, seasonNumber = 1, name = "Cat's in the Bag...", overview = "Walt and Jesse try to dispose of two bodies.", runtime = 48)
                    )
                )
            )
        ),
        TvShowDto(
            id = 300,
            name = "The Mandalorian",
            overview = "The travels of a lone bounty hunter in the outer reaches of the galaxy.",
            numberOfSeasons = 3,
            seasons = listOf(
                SeasonDto(
                    id = 3001,
                    seasonNumber = 1,
                    name = "Season 1",
                    overview = "A Mandalorian bounty hunter tracks a target.",
                    episodeCount = 2,
                    episodes = listOf(
                        EpisodeDto(id = 30001, episodeNumber = 1, seasonNumber = 1, name = "Chapter 1: The Mandalorian", overview = "A Mandalorian bounty hunter tracks a target.", runtime = 39),
                        EpisodeDto(id = 30002, episodeNumber = 2, seasonNumber = 1, name = "Chapter 2: The Child", overview = "Target in hand, the Mandalorian must contend with scavengers.", runtime = 31)
                    )
                )
            )
        )
    )

    override suspend fun fetchTvShows(): List<TvShowDto> = fakeTvShows

    override suspend fun searchTvShows(query: String): List<TvShowDto> {
        return fakeTvShows.filter { it.name.contains(query, ignoreCase = true) || it.overview.orEmpty().contains(query, ignoreCase = true) }
    }

    override suspend fun fetchTvShowDetails(id: Int): TvShowDto {
        return fakeTvShows.firstOrNull { it.id == id } ?: fakeTvShows.first()
    }

    override suspend fun fetchSeasonDetails(seriesId: Int, seasonNumber: Int): SeasonDto {
        val show = fetchTvShowDetails(seriesId)
        return show.seasons?.firstOrNull { it.seasonNumber == seasonNumber }
            ?: SeasonDto(id = 0, seasonNumber = seasonNumber, name = "Season $seasonNumber", episodes = emptyList())
    }

    override suspend fun fetchTvShowVideos(seriesId: Int): List<TmdbVideoDto> {
        return emptyList()
    }

    override suspend fun fetchTvShowCredits(seriesId: Int): CreditsResponseDto {
        return CreditsResponseDto()
    }

    override suspend fun fetchTvShowRecommendations(seriesId: Int): List<TvShowDto> {
        return fakeTvShows.shuffled()
    }
}
