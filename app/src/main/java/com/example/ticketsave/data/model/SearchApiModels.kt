package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// 1. Data Models cho SearchApi.io Google Events
data class SearchEventsResponse(
    val events: List<EventItem>? = emptyList(),
    @SerializedName("events_results") val eventsResults: List<EventItem>? = emptyList()
) {
    val allEvents: List<EventItem>
        get() = (events ?: emptyList()) + (eventsResults ?: emptyList())
}

data class EventItem(
    val title: String? = "",
    val date: String? = "",
    @SerializedName("start_time") val startTime: String? = "",
    val venue: String? = "",
    val address: List<String>? = emptyList(),
    val thumbnail: String? = null,
    val description: String? = "",
    val offers: List<TicketOffer>? = emptyList()
) {
    // Chuyển đổi DTO từ SearchApi.io sang Domain Model Ticket chính của ứng dụng
    fun toDomainModel(index: Int): Ticket {
        val eventTitle = title?.ifBlank { "Sự kiện Live Concert" } ?: "Sự kiện Live Concert"
        val venueStr = venue?.ifBlank { "Sân vận động / Nhà hát" } ?: "Sân vận động"
        val addressStr = address?.firstOrNull()?.ifBlank { "TP. Hồ Chí Minh" } ?: "TP. Hồ Chí Minh"
        val locationStr = "$venueStr, $addressStr"
        val offer = offers?.firstOrNull()
        val calculatedPrice = offer?.extractedPrice ?: (150000..850000).random().toDouble()
        val ticketUrlStr = offer?.link ?: "https://www.searchapi.io/"

        return Ticket(
            id = "SEARCHAPI-$index",
            title = eventTitle,
            category = "Concert",
            location = locationStr,
            date = date?.ifBlank { "15/12/2025" } ?: "15/12/2025",
            time = startTime?.ifBlank { "19:30" } ?: "19:30",
            price = calculatedPrice,
            originalPrice = calculatedPrice * 1.25,
            rating = 4.9,
            soldCount = (800..5000).random(),
            description = description?.ifBlank { "Sự kiện âm nhạc được đồng bộ trực tiếp từ SearchApi.io Google Events API." } ?: "Sự kiện âm nhạc được đồng bộ trực tiếp từ SearchApi.io Google Events API.",
            imageUrl = thumbnail ?: "",
            highlights = listOf(
                "Đồng bộ trực tiếp từ SearchApi Google Events API",
                "Vé điện tử xuất trình mã QR tại cổng kiểm soát",
                "Khán đài A, B, VIP tầm nhìn đẹp"
            ),
            organizer = offer?.seller ?: "Google Events Partner",
            distance = "1.2 km",
            ticketUrl = ticketUrlStr,
            ticketStatus = "available"
        )
    }
}

data class TicketOffer(
    val seller: String? = "",
    val link: String? = "",
    val price: String? = "",
    @SerializedName("extracted_price") val extractedPrice: Double? = null
)
