package com.example.ticketsave.data.api

import com.example.ticketsave.BuildConfig
import com.example.ticketsave.data.model.TmdbMovieResponseDto
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// API phim từ TMDB (https://developer.themoviedb.org)
interface TmdbApiService {

    // Danh sách phim đang chiếu tại Việt Nam
    @GET("movie/now_playing")
    suspend fun getNowPlaying(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "vi-VN",
        @Query("region") region: String = "VN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponseDto
}

object TmdbApiClient {
    private const val BASE_URL = "https://api.themoviedb.org/3/"

    // Có key mới gọi TMDB; thiếu key thì bỏ qua nguồn này
    val isConfigured: Boolean
        get() = BuildConfig.TMDB_API_KEY.isNotBlank()

    val apiKey: String
        get() = BuildConfig.TMDB_API_KEY

    // Không bật logging để key trong URL không lọt vào Logcat
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }
}
