package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// 1. Model cho danh sách đội bóng theo giải từ TheSportsDB v1
data class TeamsResponse(
    @SerializedName("teams") val teams: List<SportTeam>? = emptyList()
)

data class SportTeam(
    @SerializedName("idTeam") val id: String? = "",
    @SerializedName("strTeam") val name: String? = "",
    @SerializedName("strSport") val sport: String? = "",
    @SerializedName("strLeague") val league: String? = "",
    @SerializedName("strStadium") val stadium: String? = "",
    @SerializedName("strBadge") val badgeUrl: String? = null
)

// 2. Model cho lịch thi đấu / sự kiện thể thao từ TheSportsDB v1
data class SportsEventsResponse(
    @SerializedName("events") val events: List<SportMatchEvent>? = emptyList(),
    @SerializedName("results") val results: List<SportMatchEvent>? = emptyList()
) {
    val allEvents: List<SportMatchEvent>
        get() = (events ?: emptyList()) + (results ?: emptyList())
}

data class SportMatchEvent(
    @SerializedName("idEvent") val id: String? = "",
    @SerializedName("strEvent") val title: String? = "",
    @SerializedName("strLeague") val league: String? = "",
    @SerializedName("dateEvent") val date: String? = "",
    @SerializedName("strTime") val time: String? = "",
    @SerializedName("strVenue") val venue: String? = "",
    @SerializedName("strThumb") val thumbUrl: String? = null
) {
    // Chuyển đổi DTO từ TheSportsDB v1 sang Domain Model Ticket thuộc danh mục "Bóng đá"
    fun toDomainModel(index: Int): Ticket {
        val matchTitle = title?.ifBlank { "Trận Cầu Đỉnh Cao" } ?: "Trận Cầu Đỉnh Cao"
        val leagueName = league?.ifBlank { "Ngoại Hạng Anh Premier League" } ?: "Ngoại Hạng Anh Premier League"
        val venueName = venue?.ifBlank { "Sân vận động Quốc Tế" } ?: "Sân vận động Quốc Tế"
        val calculatedPrice = (250000..950000).random().toDouble()

        return Ticket(
            id = "SPORTS_V1_${id ?: index}",
            title = "$leagueName: $matchTitle",
            category = "Bóng đá", // Phân loại trực tiếp vào Danh mục "Bóng đá"
            location = "$venueName, Châu Âu",
            date = date?.ifBlank { "20/12/2025" } ?: "20/12/2025",
            time = time?.take(5)?.ifBlank { "21:00" } ?: "21:00",
            price = calculatedPrice,
            originalPrice = calculatedPrice * 1.3,
            rating = 4.9,
            soldCount = (3200..15000).random(),
            description = "Trận đấu hấp dẫn giải $leagueName giữa các đội bóng hàng đầu thế giới được đồng bộ trực tiếp từ TheSportsDB v1 API.",
            imageUrl = thumbUrl ?: "",
            highlights = listOf(
                "Đồng bộ trực tiếp 100% từ TheSportsDB v1 REST API",
                "Vé điện tử xuất trình mã QR tại cổng kiểm soát",
                "Khán đài A, B, VIP tầm nhìn đẹp"
            ),
            organizer = leagueName,
            distance = "1.2 km",
            venueName = venueName,
            venueCity = "Châu Âu",
            ticketStatus = "available"
        )
    }
}
