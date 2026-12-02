package com.example.ticketsave.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// DTOs cho TMDB API
data class TmdbMovieResponse(
    val results: List<TmdbMovieDto>
)

data class TmdbMovieDto(
    val id: Long,
    val title: String?,
    val overview: String?,
    val poster_path: String?,
    val backdrop_path: String?,
    val release_date: String?,
    val vote_average: Double?
) {
    val fullPosterUrl: String
        get() = if (!poster_path.isNullOrBlank()) "https://image.tmdb.org/t/p/w500$poster_path" else ""
    val fullBackdropUrl: String
        get() = if (!backdrop_path.isNullOrBlank()) "https://image.tmdb.org/t/p/w1280$backdrop_path" else ""
}

// Retrofit interface cho The Movie Database (TMDB) API
interface TmdbApiService {

    @GET("trending/movie/day")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "vi-VN"
    ): TmdbMovieResponse

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "vi-VN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse
}

// Client kết nối TMDB API
object TmdbApiClient {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    // TMDB API Key được cấu hình từ tài khoản của bạn
    const val DEFAULT_API_KEY = "170179fe433f112edfda143aff64476a"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }
}
