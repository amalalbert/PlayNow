package com.aac.playnow.data.datasource.local

import androidx.room.withTransaction
import com.aac.playnow.data.model.TvShowEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RoomTvShowLocalDataSource @Inject constructor(
    private val dao: TvShowDao,
    private val database: PlayNowDatabase
) : TvShowLocalDataSource {

    override fun observeTvShows(): Flow<List<TvShowEntity>> {
        return dao.observeTvShows()
    }

    override fun searchTvShows(query: String): Flow<List<TvShowEntity>> {
        return dao.searchTvShows(query)
    }

    override fun getTvShow(id: String): Flow<TvShowEntity?> {
        return dao.getTvShow(id)
    }

    override suspend fun replaceTvShows(shows: List<TvShowEntity>) {
        database.withTransaction {
            dao.clearTvShows()
            dao.upsertTvShows(shows)
        }
    }

    override suspend fun upsertTvShows(shows: List<TvShowEntity>) {
        dao.upsertTvShows(shows)
    }
}