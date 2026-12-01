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
        get() = BuildConfig.MOCK_API_TOKEN.ifBlank { "ticketsave-official-auth" }

    private val configuredUrl: String
        get() = BuildConfig.MOCK_API_URL.trimEnd('/').ifBlank { "http://10.0.2.2:3001" }

    suspend fun getCategories(): List<DemoEventCategory> = withContext(Dispatchers.IO) {
        val jsonStr = get("/categories")
        val json = JSONArray(jsonStr)
        (0 until json.length()).map { index ->
            val item = json.getJSONObject(index)
            DemoEventCategory(
                id = item.optString("id", "cat-$index"),
                name = item.optString("name", "Danh mục")
            )
        }
    }

    suspend fun getEvents(category: String? = null): List<DemoEvent> = withContext(Dispatchers.IO) {
        val suffix = category?.takeIf { it.isNotBlank() }
            ?.let { "?category=${URLEncoder.encode(it, "UTF-8")}" }
            .orEmpty()
        val jsonStr = get("/events$suffix")
        val json = JSONArray(jsonStr)
        (0 until json.length()).map { index ->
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
                description = item.optString("description", "Mô tả sự kiện")
            )
        }
    }

    private fun get(path: String): String {
        val urlsToTry = listOf(
            configuredUrl,
            "http://10.0.2.2:3001",
            "http://127.0.0.1:3001",
            "http://localhost:3001"
        ).distinct()

        var lastErrorMsg = ""

        for (baseUrl in urlsToTry) {
            try {
                val fullUrl = "$baseUrl$path"
                val connection = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4_000
                    readTimeout = 4_000
                    setRequestProperty("x-api-token", token)
                    setRequestProperty("Authorization", "Bearer $token")
                }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()

                if (status in 200..299) {
                    Log.d("EventApi", "Thành công kết nối HTTP REST API: $fullUrl (Token: $token)")
                    return body
                } else {
                    lastErrorMsg = "HTTP $status: $body"
                }
            } catch (e: Exception) {
                lastErrorMsg = e.localizedMessage ?: "Lỗi kết nối HTTP"
            }
        }

        throw IOException("Lỗi kết nối REST Mock API Server cổng 3001 (Token: $token). Chi tiết: $lastErrorMsg")
    }
}
