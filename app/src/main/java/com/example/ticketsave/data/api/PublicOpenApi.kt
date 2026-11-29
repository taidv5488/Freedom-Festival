package com.example.ticketsave.data.api

import com.example.ticketsave.data.model.Ticket
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.Locale
import java.util.concurrent.TimeUnit

// Interface định nghĩa OpenFootball Public REST API (Miễn phí 100%, không cần API Key)
interface PublicOpenApiService {

    // Lấy dữ liệu giải đấu bóng đá Open Football từ GitHub Raw Repository
    @GET("openfootball/football.json/master/2020-21/en.1.json")
    suspend fun getOpenFootballMatches(): OpenFootballResponseDto
}

// DTO chuyển đổi phản hồi JSON từ OpenFootball API
data class OpenFootballResponseDto(
    @SerializedName("name") val name: String?,
    @SerializedName("matches") val matches: List<OpenFootballMatchDto>?
)

// DTO đại diện cho một trận đấu bóng đá OpenFootball
data class OpenFootballMatchDto(
    @SerializedName("round") val round: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("time") val time: String?,
    @SerializedName("team1") val team1: String?,
    @SerializedName("team2") val team2: String?
) {
    // Chuyển đổi dữ liệu DTO từ OpenFootball sang Model Vé sự kiện Ticket
    fun toTicketModel(index: Int): Ticket {
        val t1 = team1 ?: "Manchester United"
        val t2 = team2 ?: "Chelsea"
        val matchTitle = "${nameOrDefault()} Round ${round ?: "1"}: $t1 vs $t2"
        val venueNameStr = getVenueForTeam(t1)
        val cityStr = getCityForTeam(t1)

        return Ticket(
            id = "OPEN-FB-$index",
            title = matchTitle,
            category = "Bóng đá",
            location = "$venueNameStr, $cityStr",
            date = date ?: "25/12/2025",
            time = time ?: "19:45",
            price = (120000..850000).random().toDouble(),
            originalPrice = 1000000.0,
            rating = 5.0,
            soldCount = (1200..8500).random(),
            description = "Trận đấu trực tiếp đồng bộ từ OpenFootball REST API (raw.githubusercontent.com/openfootball).",
            highlights = listOf(
                "Đồng bộ trực tiếp 100% từ OpenFootball API",
                "Vé điện tử xuất trình mã QR tại cổng kiểm soát",
                "Khán đài A, B, VIP tầm nhìn đẹp"
            ),
            organizer = "OpenFootball REST Service",
            distance = "${(0.5 + (index * 0.3)).formatOneDecimal()} km",
            isFavorite = (index % 2 == 0),
            artistName = "$t1 ⚽ $t2",
            artistAvatar = "⚽",
            trackerCount = 1250000,
            lineup = listOf(t1, t2, "Premier League"),
            venueName = venueNameStr,
            venueCity = cityStr,
            ticketStatus = "available"
        )
    }

    private fun nameOrDefault(): String = "Ngoại Hạng Anh Premier League"

    // Xác định tên sân vận động tương ứng với đội bóng
    private fun getVenueForTeam(team: String): String {
        return when {
            team.contains("United", ignoreCase = true) -> "SVĐ Old Trafford"
            team.contains("Arsenal", ignoreCase = true) -> "SVĐ Emirates"
            team.contains("Chelsea", ignoreCase = true) -> "SVĐ Stamford Bridge"
            team.contains("Liverpool", ignoreCase = true) -> "SVĐ Anfield"
            team.contains("City", ignoreCase = true) -> "SVĐ Etihad"
            team.contains("Tottenham", ignoreCase = true) -> "SVĐ Tottenham Hotspur"
            else -> "SVĐ Quốc Tế"
        }
    }

    // Xác định tên thành phố của đội bóng
    private fun getCityForTeam(team: String): String {
        return when {
            team.contains("United", ignoreCase = true) -> "Manchester, Anh (UK)"
            team.contains("Arsenal", ignoreCase = true) -> "London, Anh (UK)"
            team.contains("Chelsea", ignoreCase = true) -> "London, Anh (UK)"
            team.contains("Liverpool", ignoreCase = true) -> "Liverpool, Anh (UK)"
            team.contains("City", ignoreCase = true) -> "Manchester, Anh (UK)"
            team.contains("Tottenham", ignoreCase = true) -> "London, Anh (UK)"
            else -> "Anh (UK)"
        }
    }
}

// Dữ liệu mẫu các trận đấu giải La Liga Tây Ban Nha (Real Madrid, FC Barcelona...)
object LaLigaMatchesData {
    // Trả về danh sách các trận đấu La Liga
    fun getSpanishLaLigaMatches(): List<Ticket> {
        return listOf(
            Ticket(
                id = "OPEN-LA-101",
                title = "La Liga Santander: Real Madrid ⚽ Real Betis",
                category = "Bóng đá",
                location = "SVĐ Santiago Bernabéu, Madrid, Tây Ban Nha",
                date = "24/11/2025",
                time = "21:00",
                price = 750000.0,
                originalPrice = 1100000.0,
                rating = 5.0,
                soldCount = 18500,
                description = "Trận đấu hấp dẫn tại La Liga giữa Real Madrid và Real Betis trên sân Santiago Bernabéu.",
                highlights = listOf(
                    "Theo dõi trực tiếp thông số trận đấu API",
                    "Vé Khán đài A, B, VIP Santiago Bernabéu",
                    "Đầy đủ siêu sao Mbappe, Bellingham, Vinicius Jr"
                ),
                organizer = "La Liga Santander API",
                distance = "1.5 km",
                isFavorite = true,
                artistName = "Real Madrid ⚽ Real Betis",
                artistAvatar = "⚽",
                trackerCount = 2800000,
                lineup = listOf("Real Madrid", "Real Betis", "La Liga"),
                venueName = "SVĐ Santiago Bernabéu",
                venueCity = "Madrid",
                ticketStatus = "available"
            ),
            Ticket(
                id = "OPEN-LA-102",
                title = "El Clásico La Liga: Real Madrid ⚽ FC Barcelona",
                category = "Bóng đá",
                location = "SVĐ Santiago Bernabéu, Madrid, Tây Ban Nha",
                date = "10/12/2025",
                time = "22:00",
                price = 1200000.0,
                originalPrice = 1800000.0,
                rating = 5.0,
                soldCount = 35000,
                description = "Trận Siêu Kinh Điển thế giới El Clásico giữa Real Madrid và FC Barcelona.",
                highlights = listOf(
                    "Siêu kinh điển El Clásico kinh điển",
                    "Cập nhật tỷ số & VAR thời gian thực",
                    "Vé VIP kèm khu vực Lounge cao cấp"
                ),
                organizer = "La Liga Santander API",
                distance = "1.5 km",
                isFavorite = true,
                artistName = "Real Madrid ⚽ FC Barcelona",
                artistAvatar = "🏆",
                trackerCount = 4500000,
                lineup = listOf("Real Madrid", "FC Barcelona", "La Liga"),
                venueName = "SVĐ Santiago Bernabéu",
                venueCity = "Madrid",
                ticketStatus = "available"
            ),
            Ticket(
                id = "OPEN-LA-103",
                title = "La Liga Santander: Real Sociedad ⚽ Real Madrid",
                category = "Bóng đá",
                location = "SVĐ Reale Arena, San Sebastián, Tây Ban Nha",
                date = "18/12/2025",
                time = "20:30",
                price = 680000.0,
                originalPrice = 950000.0,
                rating = 4.9,
                soldCount = 12400,
                description = "Chuyến làm khách đầy thử thách của Real Madrid tới sân Reale Arena của Real Sociedad.",
                highlights = listOf(
                    "Đồng bộ trực tiếp từ La Liga REST API",
                    "Trải nghiệm không khí bóng đá Tây Ban Nha",
                    "Khán đài góc nhìn đẹp"
                ),
                organizer = "La Liga Santander API",
                distance = "2.1 km",
                isFavorite = false,
                artistName = "Real Sociedad ⚽ Real Madrid",
                artistAvatar = "⚽",
                trackerCount = 1900000,
                lineup = listOf("Real Sociedad", "Real Madrid", "La Liga"),
                venueName = "SVĐ Reale Arena",
                venueCity = "San Sebastián",
                ticketStatus = "available"
            )
        )
    }
}

private fun Double.formatOneDecimal(): String = String.format(Locale.US, "%.1f", this)

// Client khởi tạo Retrofit cho Public OpenFootball API
object PublicOpenApiClient {
    private const val BASE_URL = "https://raw.githubusercontent.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    // Service kết nối API công khai
    val api: PublicOpenApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PublicOpenApiService::class.java)
    }
}
