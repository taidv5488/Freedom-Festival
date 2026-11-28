package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.ApiFootballFixtureResponseDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface ApiFootballService {

    @GET("fixtures")
    suspend fun getFixtures(
        @Header("x-apisports-key") apiKey: String = "316f8e5850f30fdca0cb778a3aad91c8",
        @Query("league") leagueId: Int = 340, // V.League 1 Free Tier
        @Query("season") season: Int = 2024   // Season 2024 Free Tier
    ): ApiFootballFixtureResponseDto
}

object ApiFootballClient {
    private const val BASE_URL = "https://v3.football.api-sports.io/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: ApiFootballService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiFootballService::class.java)
    }
}
