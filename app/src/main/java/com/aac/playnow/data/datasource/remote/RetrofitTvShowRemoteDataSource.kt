package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.SeasonDto
import com.aac.playnow.data.model.TmdbVideoDto
import com.aac.playnow.data.model.TvShowDto
import javax.inject.Inject

class RetrofitTvShowRemoteDataSource @Inject constructor(
    private val movieApi: MovieApi
) : TvShowRemoteDataSource {

    override suspend fun fetchTvShows(): List<TvShowDto> {
        return movieApi.getTvShows().results
    }

    override suspend fun searchTvShows(query: String): List<TvShowDto> {
        if (query.isBlank()) {
            return fetchTvShows()
        }
        return movieApi.searchTvShows(query = query.trim()).results
    }

    override suspend fun fetchTvShowDetails(id: Int): TvShowDto {
        return movieApi.getTvShowDetails(id)
    }

    override suspend fun fetchSeasonDetails(seriesId: Int, seasonNumber: Int): SeasonDto {
        return movieApi.getSeasonDetails(seriesId, seasonNumber)
    }

    override suspend fun fetchTvShowVideos(seriesId: Int): List<TmdbVideoDto> {
        return movieApi.getTvShowVideos(seriesId).results
    }

    override suspend fun fetchTvShowCredits(seriesId: Int): CreditsResponseDto {
        return movieApi.getTvShowCredits(seriesId)
    }

    override suspend fun fetchTvShowRecommendations(seriesId: Int): List<TvShowDto> {
        return movieApi.getTvShowRecommendations(seriesId).results
    }
}
