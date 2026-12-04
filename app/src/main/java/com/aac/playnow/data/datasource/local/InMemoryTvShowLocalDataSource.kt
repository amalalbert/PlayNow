package com.aac.playnow.data.datasource.local

import com.aac.playnow.data.model.TvShowEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class InMemoryTvShowLocalDataSource @Inject constructor() : TvShowLocalDataSource {
    private val mutex = Mutex()
    private val storage = linkedMapOf<String, TvShowEntity>()
    private val flow = MutableStateFlow<List<TvShowEntity>>(emptyList())

    override fun observeTvShows(): Flow<List<TvShowEntity>> = flow

    override fun searchTvShows(query: String): Flow<List<TvShowEntity>> {
        return flow.map { shows ->
            shows.filter { it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
        }
    }

    override fun getTvShow(id: String): Flow<TvShowEntity?> {
        return flow.map { shows -> shows.firstOrNull { it.id == id } }
    }

    override suspend fun replaceTvShows(shows: List<TvShowEntity>) {
        mutex.withLock {
            storage.clear()
            shows.forEach { storage[it.id] = it }
            flow.value = storage.values.toList()
        }
    }

    override suspend fun upsertTvShows(shows: List<TvShowEntity>) {
        mutex.withLock {
            shows.forEach { storage[it.id] = it }
            flow.value = storage.values.toList()
        }
    }
}