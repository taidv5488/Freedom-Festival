package com.example.ticketsave.data.api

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
    private val baseUrl: String
        get() {
            return BuildConfig.MOCK_API_URL.trimEnd('/').ifBlank { "http://127.0.0.1:3001" }
        }

    suspend fun getCategories(): List<DemoEventCategory> = withContext(Dispatchers.IO) {
        val json = JSONArray(get("/categories"))
        (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            DemoEventCategory(item.getString("id"), item.getString("name"))
        }
    }

    suspend fun getEvents(category: String? = null): List<DemoEvent> = withContext(Dispatchers.IO) {
        val suffix = category?.takeIf { it.isNotBlank() }
            ?.let { "?category=${URLEncoder.encode(it, "UTF-8")}" }
            .orEmpty()
        val json = JSONArray(get("/events$suffix"))
        (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            DemoEvent(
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
                description = item.getString("description")
            )
        }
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

