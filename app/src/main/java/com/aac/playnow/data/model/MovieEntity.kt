package com.aac.playnow.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(

    @PrimaryKey
    val movieId: String,

    val movieName: String,

    val movieDescription: String,

    val duration: Int,

    val lastUpdated: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "poster_path")
    val posterPath: String? = null
)