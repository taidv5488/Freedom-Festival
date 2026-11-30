package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.SportsEventsResponse
import com.example.ticketsave.data.model.TeamsResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// 3. Retrofit Service cho TheSportsDB v1
interface TheSportsDbApi {
    @GET("search_all_teams.php")
    suspend fun getTeamsByLeague(
        @Query("l") leagueName: String
    ): TeamsResponse

    @GET("eventsnextleague.php")
    suspend fun getNextEventsByLeague(
        @Query("id") leagueId: String = "4328"
    ): SportsEventsResponse

    @GET("eventshighlights.php")
    suspend fun getHighlightsByDate(
        @Query("d") date: String
    ): SportsEventsResponse
}

object SportsRetrofitClient {
    // Key miễn phí của TheSportsDB v1 là "123"
    private const val BASE_URL = "https://www.thesportsdb.com/api/v1/json/123/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: TheSportsDbApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TheSportsDbApi::class.java)
    }
}
