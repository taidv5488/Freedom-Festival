package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// Response DTO từ TheSportsDB API (https://www.thesportsdb.com/api/v1/json/3/)
data class SportsDbEventResponseDto(
    @SerializedName("event") val events: List<SportsDbEventItemDto>? = emptyList()
)

data class SportsDbTeamResponseDto(
    @SerializedName("teams") val teams: List<SportsDbTeamItemDto>? = emptyList()
)

// DTO biểu diễn Đội bóng & Trận đấu từ TheSportsDB
data class SportsDbTeamItemDto(
    @SerializedName("idTeam") val idTeam: String?,
    @SerializedName("strTeam") val strTeam: String?,
    @SerializedName("strLeague") val strLeague: String?,
    @SerializedName("strStadium") val strStadium: String?,
    @SerializedName("strLocation") val strLocation: String?,
    @SerializedName("strBadge") val strBadge: String?,
    @SerializedName("strDescriptionEN") val strDescriptionEN: String?
) {
    fun toTicketModel(index: Int): Ticket {
        val teamName = strTeam ?: "Arsenal FC"
        val leagueName = strLeague ?: "Ngoại Hạng Anh Premier League"
        val stadiumName = strStadium?.ifBlank { "SVĐ Quốc Tế" } ?: "SVĐ Quốc Tế"
        val locationStr = strLocation?.ifBlank { "Anh (UK)" } ?: "Anh (UK)"
        val calculatedPrice = (350000..1200000).random().toDouble()

        return Ticket(
            id = "SPORTSDB_TEAM_$index",
            title = "$leagueName: $teamName ⚽ Trận Cầu Trực Tiếp",
            category = "Bóng đá",
            location = "$stadiumName, $locationStr",
            date = "24/12/2025",
            time = "20:00",
            price = calculatedPrice,
            originalPrice = calculatedPrice * 1.25,
            rating = 5.0,
            soldCount = (3500..18000).random(),
            description = strDescriptionEN?.take(220)?.ifBlank { "Trận đấu trực tiếp giải $leagueName của câu lạc bộ $teamName đồng bộ từ TheSportsDB REST API." } ?: "Trận đấu trực tiếp đồng bộ từ TheSportsDB REST API.",
            imageUrl = strBadge ?: "",
            highlights = listOf(
                "Đồng bộ trực tiếp 100% từ TheSportsDB REST API (thesportsdb.com)",
                "Vé điện tử xuất trình mã QR tại cổng kiểm soát",
                "Khán đài VIP, A, B góc nhìn tuyệt đẹp"
            ),
            organizer = leagueName,
            distance = "1.5 km",
            venueName = stadiumName,
            venueCity = locationStr,
            ticketStatus = "available"
        )
    }
}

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
