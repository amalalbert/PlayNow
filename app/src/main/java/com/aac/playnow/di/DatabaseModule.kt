package com.aac.playnow.di

import android.content.Context
import androidx.room.Room
import com.aac.playnow.data.datasource.local.MIGRATION_1_2
import com.aac.playnow.data.datasource.local.MIGRATION_2_3
import com.aac.playnow.data.datasource.local.MIGRATION_3_4
import com.aac.playnow.data.datasource.local.MIGRATION_4_5
import com.aac.playnow.data.datasource.local.MovieDao
import com.aac.playnow.data.datasource.local.PlayNowDatabase
import com.aac.playnow.data.datasource.local.TvShowDao
import com.aac.playnow.data.datasource.local.WatchedMediaDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): PlayNowDatabase {
        return Room.databaseBuilder(
            context,
            PlayNowDatabase::class.java,
            "playnow.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            .build()
    }

    @Provides
    fun provideMovieDao(
        database: PlayNowDatabase
    ): MovieDao {
        return database.movieDao()
    }

    @Provides
    fun provideTvShowDao(
        database: PlayNowDatabase
    ): TvShowDao {
        return database.tvShowDao()
    }

    @Provides
    fun provideWatchedMediaDao(
        database: PlayNowDatabase
    ): WatchedMediaDao {
        return database.watchedMediaDao()
    }
}
