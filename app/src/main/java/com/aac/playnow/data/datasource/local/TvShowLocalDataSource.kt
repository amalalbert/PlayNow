package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.TvShowEntity
import kotlinx.coroutines.flow.Flow

interface TvShowLocalDataSource {
    fun observeTvShows(): Flow<List<TvShowEntity>>
    fun searchTvShows(query: String): Flow<List<TvShowEntity>>
    fun getTvShow(id: String): Flow<TvShowEntity?>
    suspend fun replaceTvShows(shows: List<TvShowEntity>)
    suspend fun upsertTvShows(shows: List<TvShowEntity>)
}