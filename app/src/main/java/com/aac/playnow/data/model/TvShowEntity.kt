package com.aac.playnow.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tv_shows")
data class TvShowEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "poster_path") val posterPath: String? = null,
    val numberOfSeasons: Int = 1,
    val lastUpdated: Long = System.currentTimeMillis()
)