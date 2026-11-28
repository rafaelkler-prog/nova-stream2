package com.novastream.app.data.tmdb

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class TmdbPage<T>(
    val page: Int = 1,
    val results: List<T> = emptyList(),
    val total_pages: Int = 0
)

data class TmdbMovie(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val release_date: String? = null,
    val first_air_date: String? = null,
    val vote_average: Double? = null,
    val media_type: String? = null
) {
    val displayTitle: String get() = title ?: name ?: "Untitled"
    val year: String get() = (release_date ?: first_air_date ?: "").take(4)
    val posterUrl: String? get() = poster_path?.let { "https://image.tmdb.org/t/p/w500$it" }
    val backdropUrl: String? get() = backdrop_path?.let { "https://image.tmdb.org/t/p/w1280$it" }
}

interface TmdbApi {
    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("page") page: Int = 1
    ): TmdbPage<TmdbMovie>

    @GET("trending/all/week")
    suspend fun trendingWeek(): TmdbPage<TmdbMovie>

    @GET("movie/{movie_id}")
    suspend fun movieDetails(@Path("movie_id") movieId: Int): TmdbMovie

    @GET("movie/popular")
    suspend fun popularMovies(): TmdbPage<TmdbMovie>

    @GET("tv/popular")
    suspend fun popularTv(): TmdbPage<TmdbMovie>

    @GET("movie/top_rated")
    suspend fun topRatedMovies(): TmdbPage<TmdbMovie>

    @GET("movie/now_playing")
    suspend fun nowPlaying(): TmdbPage<TmdbMovie>

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genres: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): TmdbPage<TmdbMovie>
}
