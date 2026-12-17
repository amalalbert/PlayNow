package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.SeasonDto
import com.aac.playnow.data.model.TmdbVideoDto
import com.aac.playnow.data.model.TvShowDto

interface TvShowRemoteDataSource {
    suspend fun fetchTvShows(): List<TvShowDto>
    suspend fun searchTvShows(query: String): List<TvShowDto>
    suspend fun fetchTvShowDetails(id: Int): TvShowDto
    suspend fun fetchSeasonDetails(seriesId: Int, seasonNumber: Int): SeasonDto
    suspend fun fetchTvShowVideos(seriesId: Int): List<TmdbVideoDto>
    suspend fun fetchTvShowCredits(seriesId: Int): CreditsResponseDto
    suspend fun fetchTvShowRecommendations(seriesId: Int): List<TvShowDto>
}
