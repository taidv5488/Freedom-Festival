package com.example.ticketsave.data.api

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface FootballDataService {

    @GET("v4/competitions/{code}/matches")
    suspend fun getMatches(
        @Path("code") competitionCode: String = "PL", // Premier League
        @Header("X-Auth-Token") token: String = "ticketsave_demo_token"
    ): FootballDataMatchesResponseDto
}

data class FootballDataMatchesResponseDto(
    @SerializedName("matches") val matches: List<FootballDataMatchItemDto>?
)

data class FootballDataMatchItemDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("utcDate") val utcDate: String?,
    @SerializedName("homeTeam") val homeTeam: FootballDataTeamDto?,
    @SerializedName("awayTeam") val awayTeam: FootballDataTeamDto?
)

data class FootballDataTeamDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("crest") val crest: String?
)

object FootballDataClient {
    private const val BASE_URL = "https://api.football-data.org/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: FootballDataService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FootballDataService::class.java)
    }
}
