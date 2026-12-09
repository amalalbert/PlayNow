package com.aac.playnow.di

import com.aac.playnow.data.datasource.local.MovieLocalDataSource
import com.aac.playnow.data.datasource.local.RoomMovieLocalDataSource
import com.aac.playnow.data.datasource.local.RoomTvShowLocalDataSource
import com.aac.playnow.data.datasource.local.RoomWatchedMediaLocalDataSource
import com.aac.playnow.data.datasource.local.TvShowLocalDataSource
import com.aac.playnow.data.datasource.local.WatchedMediaLocalDataSource
import com.aac.playnow.data.datasource.remote.MovieRemoteDataSource
import com.aac.playnow.data.datasource.remote.RetrofitMovieRemoteDataSource
import com.aac.playnow.data.datasource.remote.RetrofitTvShowRemoteDataSource
import com.aac.playnow.data.datasource.remote.TvShowRemoteDataSource
import com.aac.playnow.domain.repository.MovieRepository
import com.aac.playnow.domain.repository.MovieRepositoryImpl
import com.aac.playnow.domain.repository.TvShowRepository
import com.aac.playnow.domain.repository.TvShowRepositoryImpl
import com.aac.playnow.domain.repository.WatchedMediaRepository
import com.aac.playnow.domain.repository.WatchedMediaRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MovieDataModule {

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(
        implementation: RetrofitMovieRemoteDataSource
    ): MovieRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLocalDataSource(
        implementation: RoomMovieLocalDataSource
    ): MovieLocalDataSource

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        implementation: MovieRepositoryImpl
    ): MovieRepository

    @Binds
    @Singleton
    abstract fun bindTvShowRemoteDataSource(
        implementation: RetrofitTvShowRemoteDataSource
    ): TvShowRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindTvShowLocalDataSource(
        implementation: RoomTvShowLocalDataSource
    ): TvShowLocalDataSource

    @Binds
    @Singleton
    abstract fun bindTvShowRepository(
        implementation: TvShowRepositoryImpl
    ): TvShowRepository

    @Binds
    @Singleton
    abstract fun bindWatchedMediaLocalDataSource(
        implementation: RoomWatchedMediaLocalDataSource
    ): WatchedMediaLocalDataSource

    @Binds
    @Singleton
    abstract fun bindWatchedMediaRepository(
        implementation: WatchedMediaRepositoryImpl
    ): WatchedMediaRepository
}
