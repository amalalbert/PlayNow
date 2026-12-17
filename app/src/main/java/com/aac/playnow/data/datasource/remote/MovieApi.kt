package com.aac.playnow.data.datasource.remote

import com.aac.playnow.data.model.CreditsResponseDto
import com.aac.playnow.data.model.MovieDto
import com.aac.playnow.data.model.SeasonDto
import com.aac.playnow.data.model.TmdbMovieResponseDto
import com.aac.playnow.data.model.TmdbTvResponseDto
import com.aac.playnow.data.model.TmdbVideosResponseDto
import com.aac.playnow.data.model.TvShowDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApi {
    // Popular movies
    @GET("movie/popular")
    suspend fun getMovies(
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponseDto

    // Search movies
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false
    ): TmdbMovieResponseDto

    // Movie details
    @GET("movie/{id}")
    suspend fun getMovie(
        @Path("id") id: Int,
        @Query("language") language: String = "en-US"
    ): MovieDto

    // Popular TV shows
    @GET("tv/popular")
    suspend fun getTvShows(
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbTvResponseDto

    // Search TV shows
    @GET("search/tv")
    suspend fun searchTvShows(
        @Query("query") query: String,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbTvResponseDto

    // TV show details
    @GET("tv/{series_id}")
    suspend fun getTvShowDetails(
        @Path("series_id") seriesId: Int,
        @Query("language") language: String = "en-US"
    ): TvShowDto

    // TV season details with episodes
    @GET("tv/{series_id}/season/{season_number}")
    suspend fun getSeasonDetails(
        @Path("series_id") seriesId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("language") language: String = "en-US"
    ): SeasonDto

    @GET("movie/{movie_id}/videos")
    suspend fun getMovieVideos(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US"
    ): TmdbVideosResponseDto

    @GET("tv/{series_id}/videos")
    suspend fun getTvShowVideos(
        @Path("series_id") seriesId: Int,
        @Query("language") language: String = "en-US"
    ): TmdbVideosResponseDto

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US"
    ): CreditsResponseDto

    @GET("tv/{series_id}/credits")
    suspend fun getTvShowCredits(
        @Path("series_id") seriesId: Int,
        @Query("language") language: String = "en-US"
    ): CreditsResponseDto

    @GET("movie/{movie_id}/recommendations")
    suspend fun getMovieRecommendations(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponseDto

    @GET("tv/{series_id}/recommendations")
    suspend fun getTvShowRecommendations(
        @Path("series_id") seriesId: Int,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbTvResponseDto
}