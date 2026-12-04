package com.aac.playnow.di

import com.aac.playnow.data.datasource.local.InMemoryMovieLocalDataSource
import com.aac.playnow.data.datasource.remote.FakeMovieRemoteDataSource
import com.aac.playnow.domain.repository.MovieRepositoryImpl

import com.aac.playnow.domain.repository.MovieRepository

class AppContainer {

    private val remoteDataSource =
        FakeMovieRemoteDataSource()

    private val localDataSource =
        InMemoryMovieLocalDataSource()

    val movieRepository: MovieRepository =
        MovieRepositoryImpl(
            remoteDataSource = remoteDataSource,
            localDataSource = localDataSource
        )
}