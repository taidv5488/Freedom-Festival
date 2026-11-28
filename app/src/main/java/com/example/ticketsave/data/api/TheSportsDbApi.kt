package com.example.ticketsave.data.api

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface TheSportsDbService {

    @GET("eventsnext.php")
    suspend fun getNextEvents(
        @Query("id") teamId: String = "133612" // Manchester United
    ): TheSportsDbEventsResponseDto

    @GET("searchteams.php")
    suspend fun searchTeams(
        @Query("t") teamName: String
    ): TheSportsDbTeamsResponseDto
}

data class TheSportsDbEventsResponseDto(
    @SerializedName("events") val events: List<TheSportsDbEventItemDto>?
)

data class TheSportsDbEventItemDto(
    @SerializedName("idEvent") val idEvent: String?,
    @SerializedName("strEvent") val strEvent: String?,
    @SerializedName("strLeague") val strLeague: String?,
    @SerializedName("strHomeTeam") val strHomeTeam: String?,
    @SerializedName("strAwayTeam") val strAwayTeam: String?,
    @SerializedName("dateEvent") val dateEvent: String?,
    @SerializedName("strTime") val strTime: String?,
    @SerializedName("strVenue") val strVenue: String?
)

data class TheSportsDbTeamsResponseDto(
    @SerializedName("teams") val teams: List<TheSportsDbTeamItemDto>?
)

data class TheSportsDbTeamItemDto(
    @SerializedName("idTeam") val idTeam: String?,
    @SerializedName("strTeam") val strTeam: String?,
    @SerializedName("strStadium") val strStadium: String?
)

object TheSportsDbClient {
    private const val BASE_URL = "https://www.thesportsdb.com/api/v1/json/3/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: TheSportsDbService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TheSportsDbService::class.java)
    }
}
