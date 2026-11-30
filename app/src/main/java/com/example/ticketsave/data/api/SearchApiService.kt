package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.SearchEventsResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Interface Retrofit API kết nối SearchApi.io Google Events Engine
interface SearchApiService {

    @GET("api/v1/search")
    suspend fun getEvents(
        @Query("engine") engine: String = "google_events",
        @Query("q") query: String,
        @Query("api_key") apiKey: String = "wckufwR1HdYMgjC7wEVBAej5"
    ): SearchEventsResponse
}

// Singleton Client khởi tạo Retrofit cho SearchApi.io
object SearchApiClient {
    private const val BASE_URL = "https://www.searchapi.io/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: SearchApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SearchApiService::class.java)
    }
}
