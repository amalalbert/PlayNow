package com.aac.playnow

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aac.playnow.data.datasource.local.PlayNowDatabase
import com.aac.playnow.data.datasource.local.RoomMovieLocalDataSource
import com.aac.playnow.data.datasource.remote.FakeMovieRemoteDataSource
import com.aac.playnow.data.repository.MovieRepository
import com.aac.playnow.domain.repository.MovieRepositoryImpl
import junit.framework.TestCase
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovieRepositoryTest {

    private lateinit var database: PlayNowDatabase
    private lateinit var repository: MovieRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            PlayNowDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        val local = RoomMovieLocalDataSource(
            dao = database.movieDao(),
            database = database
        )

        val remote = FakeMovieRemoteDataSource()

        repository = MovieRepositoryImpl(
            remoteDataSource = remote,
            localDataSource = local
        )
    }

    @After
    fun teardown() {
        database.close()
    }

}