package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.SportsDbEventResponseDto
import com.example.ticketsave.data.model.SportsDbTeamResponseDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Interface Retrofit API kết nối TheSportsDB API (https://www.thesportsdb.com/api/v1/json/123/ với API Key = 123)
interface TheSportsDbApiService {

    // Lấy danh sách đội bóng & trận đấu theo giải (Ngoại Hạng Anh l="English Premier League")
    @GET("search_all_teams.php")
    suspend fun getTeamsByLeague(
        @Query("l") leagueName: String = "English Premier League"
    ): SportsDbTeamResponseDto

    // Lấy danh sách trận đấu mùa giải Premier League (id=4328), La Liga (id=4335)
    @GET("eventsseason.php")
    suspend fun getLeagueEvents(
        @Query("id") leagueId: String = "4328",
        @Query("s") season: String = "2024-2025"
    ): SportsDbEventResponseDto

    // Tìm kiếm trận đấu thể thao theo tên
    @GET("searchevents.php")
    suspend fun searchEvents(
        @Query("e") eventName: String
    ): SportsDbEventResponseDto
}

// Client Singleton kết nối TheSportsDB API với Key miễn phí = 123
object TheSportsDbApiClient {
    private const val BASE_URL = "https://www.thesportsdb.com/api/v1/json/123/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: TheSportsDbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TheSportsDbApiService::class.java)
    }
}
