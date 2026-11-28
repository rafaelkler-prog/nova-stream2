package com.novastream.app.data.tmdb

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class TmdbRepository private constructor(private val api: TmdbApi) {
    suspend fun search(query: String): Result<List<TmdbMovie>> = runCatching {
        api.searchMulti(query.trim()).results.filter {
            it.media_type == "movie" || it.media_type == "tv" || it.media_type == null
        }
    }

    suspend fun trending(): Result<List<TmdbMovie>> = runCatching {
        api.trendingWeek().results.filter { it.media_type == "movie" || it.media_type == "tv" }
    }

    suspend fun popularMovies(): Result<List<TmdbMovie>> = runCatching {
        api.popularMovies().results.map { it.copy(media_type = "movie") }
    }

    suspend fun popularTv(): Result<List<TmdbMovie>> = runCatching {
        api.popularTv().results.map { it.copy(media_type = "tv") }
    }

    suspend fun topRated(): Result<List<TmdbMovie>> = runCatching {
        api.topRatedMovies().results.map { it.copy(media_type = "movie") }
    }

    suspend fun nowPlaying(): Result<List<TmdbMovie>> = runCatching {
        api.nowPlaying().results.map { it.copy(media_type = "movie") }
    }

    suspend fun byGenre(genreId: Int): Result<List<TmdbMovie>> = runCatching {
        api.discoverMovies(genreId.toString()).results.map { it.copy(media_type = "movie") }
    }

    suspend fun details(id: Int): Result<TmdbMovie> = runCatching { api.movieDetails(id) }

    companion object {
        fun create(readAccessToken: String): TmdbRepository {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(Interceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .apply {
                            if (readAccessToken.isNotBlank()) {
                                header("Authorization", "Bearer $readAccessToken")
                            }
                        }
                        .build()
                    chain.proceed(request)
                })
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("https://api.themoviedb.org/3/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return TmdbRepository(retrofit.create(TmdbApi::class.java))
        }
    }
}
