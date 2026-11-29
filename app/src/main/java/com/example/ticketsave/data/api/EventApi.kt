package com.example.ticketsave.data.api

import com.example.ticketsave.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class DemoEventCategory(
    val id: String,
    val name: String,
    val icon: String = "🎟️",
    val eventCount: Int = 0
)

data class DemoTicketType(
    val id: String,
    val name: String,
    val price: Double,
    val perks: List<String>
)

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
    val description: String,
    val categoryId: String = "",
    val originalPrice: Double = price.toDouble(),
    val rating: Double = 4.8,
    val soldCount: Int = 0,
    val highlights: List<String> = emptyList(),
    val organizer: String = "TicketSave Official",
    val artistName: String = "",
    val lineup: List<String> = emptyList(),
    val ticketStatus: String = "available",
    val ticketTypes: List<DemoTicketType> = emptyList()
)

object EventApi {
    private val baseUrl: String
        get() {
            return BuildConfig.MOCK_API_URL.trimEnd('/').ifBlank { "http://127.0.0.1:3001" }
        }

    suspend fun getCategories(): List<DemoEventCategory> = withContext(Dispatchers.IO) {
        val json = JSONArray(get("/categories"))
        (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            DemoEventCategory(
                id = item.getString("id"),
                name = item.getString("name"),
                icon = item.optString("icon", "🎟️"),
                eventCount = item.optInt("eventCount", 0)
            )
        }
    }

    suspend fun getEvents(category: String? = null): List<DemoEvent> = withContext(Dispatchers.IO) {
        val suffix = category?.takeIf { it.isNotBlank() }
            ?.let { "?category=${URLEncoder.encode(it, "UTF-8")}" }
            .orEmpty()
        val json = JSONArray(get("/events$suffix"))
        (0 until json.length()).map { index ->
            parseEvent(json.getJSONObject(index))
        }
    }

    suspend fun getFeaturedEvents(limit: Int = 6): List<DemoEvent> = withContext(Dispatchers.IO) {
        val json = JSONArray(get("/events/featured?limit=${limit.coerceIn(1, 20)}"))
        (0 until json.length()).map { index -> parseEvent(json.getJSONObject(index)) }
    }

    suspend fun getEvent(id: String): DemoEvent = withContext(Dispatchers.IO) {
        parseEvent(JSONObject(get("/events/${URLEncoder.encode(id, "UTF-8")}")))
    }

    private fun parseEvent(item: JSONObject): DemoEvent {
        val ticketTypesJson = item.optJSONArray("ticketTypes") ?: JSONArray()
        val ticketTypes = (0 until ticketTypesJson.length()).map { index ->
            val ticket = ticketTypesJson.getJSONObject(index)
            DemoTicketType(
                id = ticket.optString("id"),
                name = ticket.optString("name"),
                price = ticket.optDouble("price", item.optDouble("price", 0.0)),
                perks = ticket.optJSONArray("perks").toStringList()
            )
        }
        return DemoEvent(
            id = item.getString("id"),
            title = item.getString("title"),
            category = item.getString("category"),
            date = item.getString("date"),
            time = item.getString("time"),
            location = item.getString("location"),
            venueName = item.getString("venueName"),
            city = item.getString("city"),
            imageUrl = item.getString("imageUrl"),
            price = item.getInt("price"),
            description = item.getString("description"),
            categoryId = item.optString("categoryId"),
            originalPrice = item.optDouble("originalPrice", item.optDouble("price").toDouble()),
            rating = item.optDouble("rating", 4.8),
            soldCount = item.optInt("soldCount", 0),
            highlights = item.optJSONArray("highlights").toStringList(),
            organizer = item.optString("organizer", "TicketSave Official"),
            artistName = item.optString("artistName"),
            lineup = item.optJSONArray("lineup").toStringList(),
            ticketStatus = item.optString("ticketStatus", "available"),
            ticketTypes = ticketTypes
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
    }

    private fun get(path: String): String {
        val connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
        }
        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IOException("API trả lỗi $status: $body")
            body
        } finally {
            connection.disconnect()
        }
    }
}

