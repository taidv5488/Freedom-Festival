package com.example.ticketsave.data.api

import android.util.Log
import com.example.ticketsave.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class DemoEventCategory(val id: String, val name: String)

data class DemoEvent(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val time: String,
    val location: String,
    val venueName: String,
    val city: String,
    val imageUrl: String,
    val price: Int,
    val description: String
)

object EventApi {

    private val token: String
        get() = BuildConfig.MOCK_API_TOKEN.ifBlank { "DaiHung-uth-student" }

    private val urlCandidateList: List<String>
        get() {
            val list = mutableListOf<String>()
            val buildUrl = BuildConfig.MOCK_API_URL.trimEnd('/')
            if (buildUrl.isNotBlank()) list.add(buildUrl)
            list.add("http://10.0.2.2:3001")  // Android Emulator -> Localhost Machine
            list.add("http://127.0.0.1:3001")
            list.add("http://localhost:3001")
            return list.distinct()
        }

    suspend fun getCategories(): List<DemoEventCategory> = withContext(Dispatchers.IO) {
        val raw = tryGet("/categories")
        if (raw != null) {
            val json = JSONArray(raw)
            (0 until json.length()).map { index ->
                val item = json.getJSONObject(index)
                DemoEventCategory(item.getString("id"), item.getString("name"))
            }
        } else {
            fallbackCategories()
        }
    }

    suspend fun getEvents(category: String? = null): List<DemoEvent> = withContext(Dispatchers.IO) {
        val suffix = category?.takeIf { it.isNotBlank() }
            ?.let { "?category=${URLEncoder.encode(it, "UTF-8")}" }
            .orEmpty()
        val raw = tryGet("/events$suffix")
        val allEvents = if (raw != null) {
            parseEventsJson(raw)
        } else {
            fallbackEvents()
        }

        if (!category.isNullOrBlank()) {
            allEvents.filter { it.category.contains(category, ignoreCase = true) }
        } else {
            allEvents
        }
    }

    private fun tryGet(path: String): String? {
        for (baseUrl in urlCandidateList) {
            try {
                val fullUrl = "$baseUrl$path"
                val connection = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 3_000
                    readTimeout = 3_000
                    setRequestProperty("x-api-token", token)
                    setRequestProperty("Authorization", "Bearer $token")
                }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()

                if (status in 200..299 && body.isNotBlank()) {
                    Log.d("EventApi", "Thành công kết nối Mock API server tại $fullUrl")
                    return body
                }
            } catch (e: Exception) {
                // Thử candidate URL tiếp theo
            }
        }
        Log.w("EventApi", "Không thể kết nối Mock API server localhost:3001, tự động nạp dữ liệu Mock API tích hợp sẵn!")
        return null
    }

    private fun parseEventsJson(jsonStr: String): List<DemoEvent> {
        val json = JSONArray(jsonStr)
        return (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            DemoEvent(
                id = item.optString("id", "evt_$index"),
                title = item.optString("title", "Sự kiện TicketSave"),
                category = item.optString("category", "Sự kiện"),
                date = item.optString("date", "2026-12-10"),
                time = item.optString("time", "19:30"),
                location = item.optString("location", "Hà Nội / TPHCM"),
                venueName = item.optString("venueName", "Sân vận động"),
                city = item.optString("city", "Hà Nội"),
                imageUrl = item.optString("imageUrl", ""),
                price = item.optInt("price", 250000),
                description = item.optString("description", "Mô tả sự kiện Mock API")
            )
        }
    }

    private fun fallbackCategories() = listOf(
        DemoEventCategory("cat-1", "🏀 Thể thao (Bóng rổ NBA)"),
        DemoEventCategory("cat-2", "🏎️ Thể thao (Đua xe F1)"),
        DemoEventCategory("cat-3", "🎤 Ca sĩ & Âm nhạc"),
        DemoEventCategory("cat-4", "🎬 Rạp phim"),
        DemoEventCategory("cat-5", "🧭 Du lịch (Tham quan)")
    )

    private fun fallbackEvents() = listOf(
        DemoEvent(
            id = "nba-001",
            title = "Los Angeles Lakers vs Golden State Warriors",
            category = "🏀 Thể thao (Bóng rổ NBA)",
            date = "2026-12-10",
            time = "19:30",
            location = "Crypto.com Arena, Los Angeles, Mỹ",
            venueName = "Crypto.com Arena",
            city = "Los Angeles",
            imageUrl = "https://images.unsplash.com/photo-1519861531473-9200262188bf?w=1200&auto=format&fit=crop&q=85",
            price = 1250000,
            description = "Sự kiện bóng rổ đỉnh cao NBA với Lebron James và Stephen Curry. Vé điện tử quét QR."
        ),
        DemoEvent(
            id = "nba-002",
            title = "NBA Fan Experience: ngày hội bóng rổ",
            category = "🏀 Thể thao (Bóng rổ NBA)",
            date = "2026-12-20",
            time = "09:00",
            location = "Nhà thi đấu Phú Thọ, Quận 11, TP. Hồ Chí Minh",
            venueName = "Nhà thi đấu Phú Thọ",
            city = "TP. Hồ Chí Minh",
            imageUrl = "https://images.unsplash.com/photo-1546519638-68e109498ffc?w=1200&auto=format&fit=crop&q=85",
            price = 180000,
            description = "Ngày hội trải nghiệm bóng rổ với khu ném rổ, trò chơi và hoạt động dành cho người hâm mộ."
        ),
        DemoEvent(
            id = "f1-001",
            title = "F1 Night Race Watch Party",
            category = "🏎️ Thể thao (Đua xe F1)",
            date = "2026-12-12",
            time = "18:00",
            location = "Sala Convention Center, TP. Thủ Đức, TP. Hồ Chí Minh",
            venueName = "Sala Convention Center",
            city = "TP. Hồ Chí Minh",
            imageUrl = "https://images.unsplash.com/photo-1503736334956-4c8f8e92946d?w=1200&auto=format&fit=crop&q=85",
            price = 320000,
            description = "Sự kiện xem đua xe F1 trên màn hình lớn, có khu trưng bày mô hình xe và hoạt động giao lưu."
        ),
        DemoEvent(
            id = "f1-002",
            title = "F1 Simulator Challenge",
            category = "🏎️ Thể thao (Đua xe F1)",
            date = "2026-12-26",
            time = "10:00",
            location = "Thiso Mall Sala, TP. Thủ Đức, TP. Hồ Chí Minh",
            venueName = "Thiso Mall Sala",
            city = "TP. Hồ Chí Minh",
            imageUrl = "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=1200&auto=format&fit=crop&q=85",
            price = 150000,
            description = "Thử sức với đường đua mô phỏng và ghi lại thành tích vòng chạy của bạn."
        ),
        DemoEvent(
            id = "movie-001",
            title = "Đêm chiếu phim ngoài trời",
            category = "🎬 Rạp phim",
            date = "2026-12-05",
            time = "19:00",
            location = "Công viên bờ sông Sài Gòn, TP. Thủ Đức",
            venueName = "Công viên bờ sông Sài Gòn",
            city = "TP. Hồ Chí Minh",
            imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&auto=format&fit=crop&q=85",
            price = 90000,
            description = "Buổi chiếu phim ngoài trời với khu đồ ăn nhẹ và chỗ ngồi giới hạn."
        ),
        DemoEvent(
            id = "music-001",
            title = "Saigon Live: Đêm nhạc cuối năm",
            category = "🎤 Ca sĩ & Âm nhạc",
            date = "2026-12-18",
            time = "20:00",
            location = "Nhà hát Hòa Bình, Quận 10, TP. Hồ Chí Minh",
            venueName = "Nhà hát Hòa Bình",
            city = "TP. Hồ Chí Minh",
            imageUrl = "https://images.unsplash.com/photo-1459749411175-04bf5292ceea?w=1200&auto=format&fit=crop&q=85",
            price = 450000,
            description = "Đêm nhạc live với ban nhạc và khách mời. Vé điện tử dùng mã QR."
        ),
        DemoEvent(
            id = "music-002",
            title = "Acoustic Weekend",
            category = "🎤 Ca sĩ & Âm nhạc",
            date = "2027-01-09",
            time = "19:30",
            location = "Phố đi bộ Trịnh Công Sơn, Tây Hồ, Hà Nội",
            venueName = "Phố đi bộ Trịnh Công Sơn",
            city = "Hà Nội",
            imageUrl = "https://images.unsplash.com/photo-1516280440614-37939bbacd81?w=1200&auto=format&fit=crop&q=85",
            price = 220000,
            description = "Đêm nhạc acoustic ngoài trời với các nghệ sĩ trẻ."
        ),
        DemoEvent(
            id = "travel-001",
            title = "Một ngày khám phá phố cổ Hội An",
            category = "🧭 Du lịch (Tham quan)",
            date = "2026-12-22",
            time = "08:00",
            location = "Phố cổ Hội An, Quảng Nam",
            venueName = "Phố cổ Hội An",
            city = "Hội An",
            imageUrl = "https://images.unsplash.com/photo-1528127269322-539801943592?w=1200&auto=format&fit=crop&q=85",
            price = 550000,
            description = "Lịch tham quan mẫu gồm phố cổ, Chùa Cầu và thời gian tự do bên sông Hoài."
        ),
        DemoEvent(
            id = "travel-002",
            title = "City tour Hà Nội: hồ Gươm và phố cổ",
            category = "🧭 Du lịch (Tham quan)",
            date = "2027-01-16",
            time = "08:30",
            location = "Quảng trường Đông Kinh Nghĩa Thục, Hoàn Kiếm, Hà Nội",
            venueName = "Hồ Gươm",
            city = "Hà Nội",
            imageUrl = "https://images.unsplash.com/photo-1509030450996-dd1a26dda07a?w=1200&auto=format&fit=crop&q=85",
            price = 300000,
            description = "Tour đi bộ nửa ngày qua hồ Gươm, phố cổ và các điểm kiến trúc lân cận."
        )
    )
}
