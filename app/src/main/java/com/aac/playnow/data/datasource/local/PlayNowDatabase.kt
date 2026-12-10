package com.aac.playnow.data.datasource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aac.playnow.data.model.MovieEntity
import com.aac.playnow.data.model.TvShowEntity
import com.aac.playnow.data.model.WatchedEpisodeEntity
import com.aac.playnow.data.model.WatchedMediaEntity

@Database(
    entities = [MovieEntity::class, TvShowEntity::class, WatchedMediaEntity::class, WatchedEpisodeEntity::class],
    version = 5,
    exportSchema = true
)
abstract class PlayNowDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun tvShowDao(): TvShowDao
    abstract fun watchedMediaDao(): WatchedMediaDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            ALTER TABLE movies
            ADD COLUMN releaseYear INTEGER
            """
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tv_shows` (
                `id` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `poster_path` TEXT,
                `numberOfSeasons` INTEGER NOT NULL,
                `lastUpdated` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `watched_media` (
                `mediaId` TEXT NOT NULL,
                `mediaType` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `posterPath` TEXT,
                `watchedAtTimestamp` INTEGER NOT NULL,
                PRIMARY KEY(`mediaId`, `mediaType`)
            )
            """
        )
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            ALTER TABLE `watched_media`
            ADD COLUMN `status` TEXT NOT NULL DEFAULT 'COMPLETED'
            """
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `watched_episodes` (
                `tvShowId` TEXT NOT NULL,
                `seasonNumber` INTEGER NOT NULL,
                `episodeId` TEXT NOT NULL,
                `episodeNumber` INTEGER NOT NULL,
                `isCompleted` INTEGER NOT NULL DEFAULT 1,
                PRIMARY KEY(`tvShowId`, `seasonNumber`, `episodeId`)
            )
            """
        )
    }
}
