package com.aac.playnow.domain.repository

import android.util.Log
import com.aac.playnow.data.datasource.local.TvShowLocalDataSource
import com.aac.playnow.data.datasource.remote.TvShowRemoteDataSource
import com.aac.playnow.data.mapper.selectTrailer
import com.aac.playnow.data.mapper.toDomain
import com.aac.playnow.data.mapper.toEntity
import com.aac.playnow.domain.model.Credits
import com.aac.playnow.domain.model.Season
import com.aac.playnow.domain.model.Trailer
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

        try {
            val remote = remoteDataSource.searchTvShows(query).map { it.toDomain() }
            localDataSource.upsertTvShows(remote.map { it.toEntity() })
            emit(remote)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Network search TV shows failed: ${exception.message}")
        }
    }

    override fun getTvShow(id: String): Flow<TvShow?> = flow {
        val numericId = id.toIntOrNull()

        val localEntity = localDataSource.getTvShow(id).first()
        if (localEntity != null) {
            emit(localEntity.toDomain())
        }

        if (numericId != null) {
            try {
                val remoteDto = remoteDataSource.fetchTvShowDetails(numericId)
                val domainShow = remoteDto.toDomain()
                localDataSource.upsertTvShows(listOf(domainShow.toEntity()))
                emit(domainShow)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("::PlayNow::", "Error fetching TV show details for $id: ${exception.message}")
                if (localEntity == null) {
                    emit(null)
                }
            }
        } else if (localEntity == null) {
            emit(null)
        }
    }

    override suspend fun fetchTvShowDetails(id: String): TvShow? {
        val numericId = id.toIntOrNull() ?: return null
        return try {
            val dto = remoteDataSource.fetchTvShowDetails(numericId)
            dto.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception:${exception.cause}:${exception.message} ")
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
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception:${exception.cause}:${exception.message} ")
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

    override suspend fun fetchTrailer(
        tvShowId: String
    ): Trailer? {

        val numericId = tvShowId.toIntOrNull() ?: return null

        return try {
            remoteDataSource
                .fetchTvShowVideos(numericId)
                .selectTrailer()

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception:${exception.cause}:${exception.message} ")
            null
        }
    }

    override suspend fun fetchCredits(tvShowId: String): Credits? {
        val numericId = tvShowId.toIntOrNull() ?: return null

        return try {
            remoteDataSource
                .fetchTvShowCredits(numericId)
                .toDomain()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception fetching credits: ${exception.message}")
            null
        }
    }

    override suspend fun fetchRecommendations(tvShowId: String): List<TvShow> {
        val numericId = tvShowId.toIntOrNull() ?: return emptyList()

        return try {
            remoteDataSource
                .fetchTvShowRecommendations(numericId)
                .map { it.toDomain() }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e("::PlayNow::", "Exception fetching TV show recommendations: ${exception.message}")
            emptyList()
        }
    }
}
