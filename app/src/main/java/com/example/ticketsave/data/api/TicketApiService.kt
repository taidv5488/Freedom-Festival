package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.ArtistDto
import com.example.ticketsave.data.model.TicketDto
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Interface định nghĩa Retrofit API Endpoint chính của ứng dụng TicketSave
interface TicketApiService {

    // Gọi danh sách các vé sự kiện theo danh mục và từ khóa tìm kiếm
    @GET("events")
    suspend fun getEvents(
        @Query("category") category: String? = null,
        @Query("query") query: String? = null
    ): List<TicketDto>

    // Gọi danh sách nghệ sĩ nổi bật
    @GET("artists")
    suspend fun getArtists(): List<ArtistDto>

    // Gọi danh sách các trận đấu bóng đá
    @GET("football/fixtures")
    suspend fun getFootballFixtures(): List<TicketDto>
}

// Client khởi tạo Retrofit kết nối API Server chính của TicketSave
object TicketApiClient {
    private const val BASE_URL = "https://raw.githubusercontent.com/ticketsave-official/api/main/"

    // Cấu hình OkHttpClient với thời gian chờ 15 giây
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Service kết nối API Retrofit
    val apiService: TicketApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TicketApiService::class.java)
    }
}
