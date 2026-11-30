package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// 1. Data Models cho SearchApi.io Google Events
data class SearchEventsResponse(
    val events: List<EventItem>? = emptyList(),
    @SerializedName("events_results") val eventsResults: List<EventItem>? = emptyList(),
    @SerializedName("organic_results") val organicResults: List<EventItem>? = emptyList()
) {
    val allEvents: List<EventItem>
        get() {
            val list = mutableListOf<EventItem>()
            events?.let { list.addAll(it) }
            eventsResults?.let { list.addAll(it) }
            organicResults?.let { list.addAll(it) }
            return list.distinctBy { it.title }
        }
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
    fun toDomainModel(index: Int, categoryName: String = "Concert"): Ticket {
        val eventTitle = title?.ifBlank { "Live Concert SearchApi Google Events #$index" } ?: "Live Concert SearchApi #$index"
        val venueStr = venue?.ifBlank { "Sân vận động / Nhà hát Thành Phố" } ?: "Sân vận động / Nhà hát Thành Phố"
        val addressStr = address?.firstOrNull()?.ifBlank { "TP. Hồ Chí Minh" } ?: "TP. Hồ Chí Minh"
        val locationStr = "$venueStr, $addressStr"
        val offer = offers?.firstOrNull()
        val calculatedPrice = offer?.extractedPrice ?: (180000..950000).random().toDouble()
        val ticketUrlStr = offer?.link ?: "https://www.searchapi.io/"

        val cat = if (categoryName.isBlank() || categoryName == "Tất cả") "Concert" else categoryName

        return Ticket(
            id = "SEARCHAPI-$index",
            title = eventTitle,
            category = cat,
            location = locationStr,
            date = date?.ifBlank { "18/12/2025" } ?: "18/12/2025",
            time = startTime?.ifBlank { "19:30" } ?: "19:30",
            price = calculatedPrice,
            originalPrice = calculatedPrice * 1.3,
            rating = 4.9,
            soldCount = (1200..6500).random(),
            description = description?.ifBlank { "Sự kiện âm nhạc & nghệ thuật live được đồng bộ trực tiếp từ SearchApi.io Google Events Engine." } ?: "Sự kiện âm nhạc & nghệ thuật live được đồng bộ trực tiếp từ SearchApi.io Google Events Engine.",
            imageUrl = thumbnail ?: "",
            highlights = listOf(
                "Đồng bộ trực tiếp 100% từ SearchApi.io Google Events Engine",
                "Vé điện tử xuất trình mã QR tại cổng kiểm soát",
                "Khán đài A, B, VIP tầm nhìn đẹp"
            ),
            organizer = offer?.seller ?: "Google Events Partner",
            distance = "0.8 km",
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
