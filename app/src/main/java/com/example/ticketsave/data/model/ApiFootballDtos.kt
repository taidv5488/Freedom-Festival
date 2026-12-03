package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

data class ApiFootballFixtureResponseDto(
    @SerializedName("response") val response: List<ApiFootballFixtureItemDto>?
)

data class ApiFootballFixtureItemDto(
    @SerializedName("fixture") val fixture: ApiFootballFixtureDetailDto?,
    @SerializedName("league") val league: ApiFootballLeagueDetailDto?,
    @SerializedName("teams") val teams: ApiFootballTeamsDto?
) {
    fun toDomainModel(): Ticket {
        val homeTeamName = teams?.home?.name ?: "Hà Nội FC"
        val awayTeamName = teams?.away?.name ?: "Hải Phòng FC"
        val matchTitle = "${league?.name ?: "V.League 1"}: $homeTeamName vs $awayTeamName"

        val rawVenue = fixture?.venue?.name
        val rawCity = fixture?.venue?.city

        val venueNameStr = if (!rawVenue.isNullOrBlank()) rawVenue else getRealStadiumForTeam(homeTeamName)
        val cityStr = if (!rawCity.isNullOrBlank()) rawCity else getRealCityForTeam(homeTeamName)

        return Ticket(
            id = "FB-" + (fixture?.id ?: (1000..9999).random()),
            title = matchTitle,
            category = "Bóng đá",
            location = if (cityStr.isNotBlank()) "$venueNameStr, $cityStr" else venueNameStr,
            date = fixture?.date?.take(10) ?: "20/10/2025",
            time = fixture?.date?.drop(11)?.take(5) ?: "19:15",
            price = 150000.0,
            originalPrice = 250000.0,
            rating = 4.9,
            soldCount = 9500,
            description = "Trận đấu bóng đá trực tuyến nhận từ API-Football (v3.football.api-sports.io). Tỷ số & thông số VAR cập nhật theo thời gian thực.",
            highlights = listOf(
                "Đã kiểm duyệt dữ liệu API-Football Live",
                "Vé Khán đài A, B, C/D điện tử",
                "Tặng cờ CĐV tại cửa kiểm soát vé"
            ),
            organizer = "API-Football & VPF",
            distance = "1.2 km",
            isFavorite = true,
            artistName = "$homeTeamName ⚽ $awayTeamName",
            artistAvatar = "⚽",
            trackerCount = 980000,
            lineup = listOf(homeTeamName, awayTeamName, league?.name ?: "V-League"),
            venueName = venueNameStr,
            venueCity = cityStr,
            ticketStatus = "available"
        )
    }

    private fun getRealStadiumForTeam(team: String): String {
        return when {
            team.contains("Manchester United", ignoreCase = true) -> "SVĐ Old Trafford"
            team.contains("Liverpool", ignoreCase = true) -> "SVĐ Anfield"
            team.contains("Real Madrid", ignoreCase = true) -> "SVĐ Santiago Bernabéu"
            team.contains("Barcelona", ignoreCase = true) -> "SVĐ Camp Nou"
            team.contains("Arsenal", ignoreCase = true) -> "SVĐ Emirates"
            team.contains("Chelsea", ignoreCase = true) -> "SVĐ Stamford Bridge"
            team.contains("Manchester City", ignoreCase = true) -> "SVĐ Etihad"
            team.contains("Hà Nội", ignoreCase = true) -> "SVĐ Hàng Đẫy"
            team.contains("Nam Định", ignoreCase = true) -> "SVĐ Thiên Trường"
            team.contains("Hải Phòng", ignoreCase = true) -> "SVĐ Lạch Tray"
            else -> "Sân vận động Quốc Gia"
        }
    }

    private fun getRealCityForTeam(team: String): String {
        return when {
            team.contains("Manchester", ignoreCase = true) -> "Manchester, Anh (UK)"
            team.contains("Liverpool", ignoreCase = true) -> "Liverpool, Anh (UK)"
            team.contains("Madrid", ignoreCase = true) -> "Madrid, Tây Ban Nha"
            team.contains("Barcelona", ignoreCase = true) -> "Barcelona, Tây Ban Nha"
            team.contains("Arsenal", ignoreCase = true) || team.contains("Chelsea", ignoreCase = true) -> "London, Anh (UK)"
            team.contains("Hà Nội", ignoreCase = true) -> "Hà Nội"
            team.contains("Nam Định", ignoreCase = true) -> "Nam Định"
            team.contains("Hải Phòng", ignoreCase = true) -> "Hải Phòng"
            else -> "Quốc tế"
        }
    }
}

data class ApiFootballFixtureDetailDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("date") val date: String?,
    @SerializedName("venue") val venue: ApiFootballVenueDto?
)

data class ApiFootballVenueDto(
    @SerializedName("name") val name: String?,
    @SerializedName("city") val city: String?
)

data class ApiFootballLeagueDetailDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("country") val country: String?
)

data class ApiFootballTeamsDto(
    @SerializedName("home") val home: ApiFootballTeamItemDto?,
    @SerializedName("away") val away: ApiFootballTeamItemDto?
)

data class ApiFootballTeamItemDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("logo") val logo: String?
)
