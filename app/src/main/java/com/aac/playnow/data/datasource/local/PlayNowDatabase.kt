package com.aac.playnow.data.datasource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aac.playnow.data.model.MovieEntity
import com.aac.playnow.data.model.TvShowEntity

@Database(
    entities = [MovieEntity::class, TvShowEntity::class],
    version = 3,
    exportSchema = true
)
abstract class PlayNowDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun tvShowDao(): TvShowDao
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