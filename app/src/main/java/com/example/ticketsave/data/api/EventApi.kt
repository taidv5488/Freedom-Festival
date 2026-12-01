package com.example.ticketsave.data.api

import android.util.Log
import com.example.ticketsave.BuildConfig
import com.example.ticketsave.data.model.Ticket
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
    val source: String,
    val configured: Boolean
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
    val price: Double?,
    val description: String,
    val source: String,
    val sourceUrl: String,
    val dataType: String,
    val rating: Double,
    val ticketStatus: String,
    val latitude: Double?,
    val longitude: Double?,
    val homeTeam: String,
    val awayTeam: String
)

fun DemoEvent.toTicket(): Ticket = Ticket(
    id = id,
    title = title,
    category = category,
    location = location.ifBlank { "Địa điểm chưa được nguồn API cung cấp" },
    date = date.ifBlank { "Chưa công bố" },
    time = time,
    price = price ?: 0.0,
    originalPrice = price ?: 0.0,
    imageUrl = imageUrl,
    rating = rating,
    soldCount = 0,
    description = description,
    organizer = source,
    artistName = listOf(homeTeam, awayTeam).filter { it.isNotBlank() }.joinToString(" vs "),
    lineup = listOf(homeTeam, awayTeam).filter { it.isNotBlank() },
    venueName = venueName,
    venueCity = city,
    ticketStatus = ticketStatus,
    eventUrl = sourceUrl,
    sourceName = source,
    dataType = dataType,
    latitude = latitude,
    longitude = longitude
)

object EventApi {
    private val token: String
        get() = BuildConfig.MOCK_API_TOKEN

    private val configuredUrl: String
        get() = BuildConfig.EVENT_API_URL.trimEnd('/').ifBlank { "http://10.0.2.2:3001" }

    suspend fun getCategories(): List<DemoEventCategory> = withContext(Dispatchers.IO) {
        val response = get("/categories")
        val items = runCatching { JSONObject(response).optJSONArray("data") }.getOrNull() ?: JSONArray(response)
        (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            DemoEventCategory(
                id = item.optString("id", "cat-$index"),
                name = item.optString("name", "Danh mục"),
                source = item.optString("source", ""),
                configured = item.optBoolean("configured", true)
            )
        }
    }

    suspend fun getEvents(
        category: String? = null,
        query: String? = null,
        city: String? = null
    ): List<DemoEvent> = withContext(Dispatchers.IO) {
        val queryParts = listOfNotNull(
            category?.takeIf { it.isNotBlank() }?.let { "category=${encode(it)}" },
            query?.takeIf { it.isNotBlank() }?.let { "query=${encode(it)}" },
            city?.takeIf { it.isNotBlank() }?.let { "city=${encode(it)}" }
        )
        val suffix = if (queryParts.isEmpty()) "" else "?${queryParts.joinToString("&")}"
        val root = JSONObject(get("/events$suffix"))
        val items = root.optJSONArray("data") ?: JSONArray()
        (0 until items.length()).map { index -> items.getJSONObject(index).toDemoEvent(index) }
    }

    private fun JSONObject.toDemoEvent(index: Int) = DemoEvent(
        id = optString("id", "evt_$index"),
        title = optString("title", "Sự kiện"),
        category = optString("category", "Sự kiện"),
        date = optString("date", ""),
        time = optString("time", ""),
        location = optString("location", ""),
        venueName = optString("venueName", ""),
        city = optString("city", ""),
        imageUrl = optString("imageUrl", ""),
        price = if (isNull("price")) null else optDouble("price"),
        description = optString("description", ""),
        source = optString("source", "External API"),
        sourceUrl = optString("sourceUrl", ""),
        dataType = optString("dataType", "schedule-only"),
        rating = if (isNull("rating")) 0.0 else optDouble("rating"),
        ticketStatus = optString("ticketStatus", "schedule-only"),
        latitude = if (isNull("latitude")) null else optDouble("latitude"),
        longitude = if (isNull("longitude")) null else optDouble("longitude"),
        homeTeam = optString("homeTeam", ""),
        awayTeam = optString("awayTeam", "")
    )

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    private fun get(path: String): String {
        val bases = listOf(
            configuredUrl,
            "http://10.0.2.2:3001",
            "http://127.0.0.1:3001",
            "http://localhost:3001"
        ).distinct()
        var lastMessage = "Không thể kết nối API sự kiện."
        for (base in bases) {
            val connection = (URL("$base$path").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 12_000
                setRequestProperty("Authorization", "Bearer $token")
            }
            try {
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status in 200..299) {
                    Log.d("EventApi", "GET $path -> HTTP $status")
                    return body
                }
                lastMessage = "HTTP $status: ${runCatching { JSONObject(body).optString("message") }.getOrNull().orEmpty()}"
            } catch (error: Exception) {
                lastMessage = error.localizedMessage ?: lastMessage
            } finally {
                connection.disconnect()
            }
        }
        throw IOException(lastMessage)
    }
}
