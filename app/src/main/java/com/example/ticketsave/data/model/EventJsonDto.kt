package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// Một sự kiện trong api/events.json (sự kiện, ca sĩ, âm nhạc, bóng đá, thể thao, du lịch...)
data class EventJsonDto(
    @SerializedName("id") val id: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("location") val location: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("time") val time: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("originalPrice") val originalPrice: Double?,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("highlights") val highlights: List<String>?,
    @SerializedName("organizer") val organizer: String?,
    @SerializedName("artistName") val artistName: String?,
    @SerializedName("lineup") val lineup: List<String>?,
    @SerializedName("venueName") val venueName: String?,
    @SerializedName("venueCity") val venueCity: String?,
    @SerializedName("ticketStatus") val ticketStatus: String?,
    @SerializedName("ticketUrl") val ticketUrl: String?,
    @SerializedName("eventUrl") val eventUrl: String?
) {
    // Thiếu id hoặc tên thì bỏ qua dòng đó; không tự bịa số liệu cho trường bị thiếu
    fun toDomainModel(): Ticket? {
        val eventId = id?.takeIf { it.isNotBlank() } ?: return null
        val eventTitle = title?.takeIf { it.isNotBlank() } ?: return null
        val eventPrice = price ?: 0.0

        return Ticket(
            id = eventId,
            title = eventTitle,
            category = category ?: "Sự kiện",
            location = location ?: "",
            date = date ?: "",
            time = time ?: "",
            price = eventPrice,
            originalPrice = originalPrice ?: eventPrice,
            imageUrl = imageUrl ?: "",
            rating = 0.0,
            soldCount = 0,
            description = description ?: "",
            highlights = highlights ?: emptyList(),
            organizer = organizer ?: "",
            distance = "",
            artistName = artistName ?: "",
            trackerCount = 0,
            lineup = lineup ?: emptyList(),
            venueName = venueName ?: location ?: "",
            venueCity = venueCity ?: "",
            ticketStatus = ticketStatus ?: "available",
            ticketUrl = ticketUrl ?: "",
            eventUrl = eventUrl ?: ""
        )
    }
}
