package com.example.ticketsave.data.api

import com.example.ticketsave.BuildConfig
import com.example.ticketsave.data.model.ArtistDto
import com.example.ticketsave.data.model.EventJsonDto
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

// API riêng của TicketSave: các file JSON nằm ngay trong repo GitHub (thư mục api/), không cần key hay server
interface EventsApiService {

    @GET
    suspend fun getEvents(@Url url: String): List<EventJsonDto>

    @GET
    suspend fun getArtists(@Url url: String): List<ArtistDto>
}

object EventsApiClient {
    private const val HOST_URL = "https://raw.githubusercontent.com/"

    // Địa chỉ đầy đủ của từng file; trả về rỗng nếu chưa cấu hình API_BASE_URL
    fun eventsUrl(): String = fileUrl("events.json")
    fun artistsUrl(): String = fileUrl("artists.json")

    private fun fileUrl(fileName: String): String {
        val base = BuildConfig.API_BASE_URL.trim()
        return if (base.isBlank()) "" else base.trimEnd('/') + "/" + fileName
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: EventsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(HOST_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EventsApiService::class.java)
    }
}
