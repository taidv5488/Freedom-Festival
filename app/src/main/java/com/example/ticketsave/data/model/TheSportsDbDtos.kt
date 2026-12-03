package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// Response DTO từ TheSportsDB API (https://www.thesportsdb.com/api/v1/json/3/)
data class SportsDbEventResponseDto(
    @SerializedName("event") val events: List<SportsDbEventItemDto>? = emptyList()
)

// DTO biểu diễn một trận đấu thể thao từ TheSportsDB
data class SportsDbEventItemDto(
    @SerializedName("idEvent") val idEvent: String?,
    @SerializedName("strEvent") val strEvent: String?,
    @SerializedName("strLeague") val strLeague: String?,
    @SerializedName("dateEvent") val dateEvent: String?,
    @SerializedName("strTime") val strTime: String?,
    @SerializedName("strVenue") val strVenue: String?,
    @SerializedName("strCountry") val strCountry: String?,
    @SerializedName("strThumb") val strThumb: String?,
    @SerializedName("strDescriptionEN") val strDescriptionEN: String?
) {
    // Chuyển đổi DTO từ TheSportsDB sang Domain Model Ticket
    fun toDomainModel(index: Int): Ticket {
        val matchTitle = strEvent?.ifBlank { "Trận Cầu Đỉnh Cao SportsDB #$index" } ?: "Trận Cầu Đỉnh Cao SportsDB #$index"
        val leagueName = strLeague?.ifBlank { "Bóng đá Quốc tế" } ?: "Bóng đá Quốc tế"
        val venueStr = strVenue?.ifBlank { "SVĐ Quốc Tế" } ?: "SVĐ Quốc Tế"
        val countryStr = strCountry?.ifBlank { "Châu Âu" } ?: "Châu Âu"
        val locationStr = "$venueStr, $countryStr"
        val calculatedPrice = (220000..880000).random().toDouble()

        return Ticket(
            id = "SPORTSDB_${idEvent ?: index}",
            title = "$leagueName: $matchTitle",
            category = "Bóng đá",
            location = locationStr,
            date = dateEvent?.ifBlank { "15/12/2025" } ?: "15/12/2025",
            time = strTime?.take(5)?.ifBlank { "20:00" } ?: "20:00",
            price = calculatedPrice,
            originalPrice = calculatedPrice * 1.3,
            rating = 4.9,
            soldCount = (2500..12000).random(),
            description = strDescriptionEN?.take(200)?.ifBlank { "Trận đấu trực tiếp đồng bộ từ TheSportsDB REST API (https://www.thesportsdb.com)." } ?: "Trận đấu trực tiếp đồng bộ từ TheSportsDB REST API.",
            imageUrl = strThumb ?: "",
            highlights = listOf(
                "Đồng bộ trực tiếp 100% từ TheSportsDB REST API",
                "Vé điện tử xuất trình mã QR tại cổng kiểm soát",
                "Khán đài A, B, VIP tầm nhìn đẹp"
            ),
            organizer = leagueName,
            distance = "1.5 km",
            venueName = venueStr,
            venueCity = countryStr,
            ticketStatus = "available"
        )
    }
}
