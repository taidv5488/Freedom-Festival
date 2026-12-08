package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale

data class TmdbMovieResponseDto(
    @SerializedName("results") val results: List<TmdbMovieDto>? = emptyList()
)

data class TmdbMovieDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("title") val title: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?
) {
    // TMDB không có giá vé, suất chiếu hay rạp: giá là giá cố định "Demo", các trường còn lại để trống
    fun toDomainModel(): Ticket? {
        val movieId = id ?: return null
        val movieTitle = title?.takeIf { it.isNotBlank() } ?: return null
        val demoPrice = 90000.0

        return Ticket(
            id = "TMDB_$movieId",
            title = movieTitle,
            category = "Rạp phim",
            location = "Rạp chiếu phim (Demo)",
            date = formatDate(releaseDate),
            time = "19:00",
            price = demoPrice,
            originalPrice = demoPrice,
            imageUrl = posterPath?.takeIf { it.isNotBlank() }?.let { "https://image.tmdb.org/t/p/w500$it" } ?: "",
            rating = ((voteAverage ?: 0.0) / 2.0 * 10).toInt() / 10.0,
            soldCount = 0,
            description = overview?.takeIf { it.isNotBlank() } ?: "Chưa có mô tả cho phim này.",
            highlights = listOf("Giá vé: Demo (cố định)", "Dữ liệu phim từ TMDB"),
            organizer = "TMDB",
            distance = "",
            trackerCount = 0,
            venueName = "Rạp chiếu phim (Demo)",
            venueCity = "Việt Nam",
            ticketStatus = "available",
            eventUrl = "https://www.themoviedb.org/movie/$movieId"
        )
    }

    // TMDB trả yyyy-MM-dd, app dùng dd/MM/yyyy
    private fun formatDate(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(raw)
            if (parsed == null) raw else SimpleDateFormat("dd/MM/yyyy", Locale.US).format(parsed)
        } catch (e: Exception) {
            raw
        }
    }
}
