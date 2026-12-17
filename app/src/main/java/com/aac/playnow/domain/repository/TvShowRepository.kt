package com.aac.playnow.domain.repository

import com.aac.playnow.domain.model.Credits
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.Trailer
import com.aac.playnow.domain.model.TvShow
import kotlinx.coroutines.flow.Flow

interface TvShowRepository {
    fun observeTvShows(): Flow<List<TvShow>>
    fun searchTvShows(query: String): Flow<List<TvShow>>
    fun getTvShow(id: String): Flow<TvShow?>
    suspend fun fetchTvShowDetails(id: String): TvShow?
    suspend fun fetchSeasonDetails(seriesId: String, seasonNumber: Int): Season?
    suspend fun refreshTvShows()
    suspend fun fetchTrailer(tvShowId: String): Trailer?
    suspend fun fetchCredits(tvShowId: String): Credits?
    suspend fun fetchRecommendations(tvShowId: String): List<TvShow>
}
