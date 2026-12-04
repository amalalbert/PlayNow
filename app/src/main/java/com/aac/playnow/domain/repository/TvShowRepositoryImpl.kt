package com.aac.playnow.domain.repository

import com.aac.playnow.data.datasource.local.TvShowLocalDataSource
import com.aac.playnow.data.datasource.remote.TvShowRemoteDataSource
import com.aac.playnow.data.mapper.toDomain
import com.aac.playnow.data.mapper.toEntity
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.TvShow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TvShowRepositoryImpl @Inject constructor(
    private val remoteDataSource: TvShowRemoteDataSource,
    private val localDataSource: TvShowLocalDataSource
) : TvShowRepository {

    override fun observeTvShows(): Flow<List<TvShow>> {
        return localDataSource.observeTvShows().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchTvShows(query: String): Flow<List<TvShow>> = flow {
        if (query.isBlank()) {
            emitAll(observeTvShows())
            return@flow
        }

        val cached = localDataSource.searchTvShows(query).first().map { it.toDomain() }
        emit(cached)

        val remote = remoteDataSource.searchTvShows(query).map { it.toDomain() }
        localDataSource.upsertTvShows(remote.map { it.toEntity() })
        emit(remote)
    }

    override fun getTvShow(id: String): Flow<TvShow?> {
        return localDataSource.getTvShow(id).map { it?.toDomain() }
    }

    override suspend fun fetchTvShowDetails(id: String): TvShow? {
        val numericId = id.toIntOrNull() ?: return null
        return try {
            val dto = remoteDataSource.fetchTvShowDetails(numericId)
            dto.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun fetchSeasonDetails(seriesId: String, seasonNumber: Int): Season? {
        val numericId = seriesId.toIntOrNull() ?: return null
        return try {
            val dto = remoteDataSource.fetchSeasonDetails(numericId, seasonNumber)
            dto.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun refreshTvShows() {
        try {
            val remote = remoteDataSource.fetchTvShows()
            if (remote.isNotEmpty()) {
                val domain = remote.map { it.toDomain() }
                localDataSource.replaceTvShows(domain.map { it.toEntity() })
            }
        } catch (e: CancellationException) {
            throw e
        }
    }
}