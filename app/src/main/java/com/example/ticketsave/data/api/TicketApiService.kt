package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.ArtistDto
import com.example.ticketsave.data.model.TicketDto
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface TicketApiService {

    @GET("events")
    suspend fun getEvents(
        @Query("category") category: String? = null,
        @Query("query") query: String? = null
    ): List<TicketDto>

    @GET("artists")
    suspend fun getArtists(): List<ArtistDto>

    @GET("football/fixtures")
    suspend fun getFootballFixtures(): List<TicketDto>
}

object TicketApiClient {
    private const val BASE_URL = "https://raw.githubusercontent.com/ticketsave-official/api/main/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: TicketApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TicketApiService::class.java)
    }
}
