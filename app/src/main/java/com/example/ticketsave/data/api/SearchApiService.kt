package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.SearchEventsResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 2. Retrofit Service cho SearchApi.io
interface SearchApiService {
    @GET("api/v1/search")
    suspend fun getEvents(
        @Query("engine") engine: String = "google_events",
        @Query("q") query: String,
        @Query("api_key") apiKey: String = "wckufwR1HdYMgjC7wEVBAej5"
    ): SearchEventsResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://www.searchapi.io/"

    val api: SearchApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SearchApiService::class.java)
    }
}
