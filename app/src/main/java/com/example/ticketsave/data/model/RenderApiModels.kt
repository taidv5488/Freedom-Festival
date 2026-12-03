package com.example.ticketsave.data.model

import com.google.gson.annotations.SerializedName

// DTO danh mục từ Render Backend
data class RenderCategoryDto(
    @SerializedName("id") val id: String? = "",
    @SerializedName("name") val name: String? = ""
)

// DTO nghệ sĩ từ Render Backend (dùng cho cả GET /artists và trường performers trong GET /events)
data class RenderArtistDto(
    @SerializedName("id") val id: String? = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("genre") val genre: String? = "",
    @SerializedName("kind") val kind: String? = "",
    @SerializedName("bio") val bio: String? = "",
    @SerializedName("imageUrl") val imageUrl: String? = ""
) {
    fun toDomainModel(): Artist {
        return Artist(
            id = id?.ifBlank { "ART_${System.currentTimeMillis()}" } ?: "ART_${System.currentTimeMillis()}",
            name = name?.ifBlank { "Nghệ sĩ TicketSave" } ?: "Nghệ sĩ TicketSave",
            avatarEmoji = "🎤",
            genre = genre?.ifBlank { "V-Pop" } ?: "V-Pop",
            trackerCount = 15000,
            upcomingEventsCount = 3,
            isTracking = false,
            artistUrl = imageUrl ?: ""
        )
    }
}

// DTO địa điểm sự kiện từ Render Backend
data class RenderVenueDto(
    @SerializedName("id") val id: String? = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("city") val city: String? = "",
    @SerializedName("address") val address: String? = "",
    @SerializedName("lat") val lat: Double? = 10.7769,
    @SerializedName("lng") val lng: Double? = 106.7009
)

// DTO hạng vé từ Render Backend
data class RenderTicketTierDto(
    @SerializedName("type") val type: String? = "Standard",
    @SerializedName("price") val price: Double? = 150000.0,
    @SerializedName("quantity") val quantity: Int? = 100,
    @SerializedName("sold") val sold: Int? = 10
)

// DTO thông tin sự kiện từ Render Backend
data class RenderEventDto(
    @SerializedName("id") val id: String? = "",
    @SerializedName("title") val title: String? = "",
    @SerializedName("category") val category: String? = "",
    @SerializedName("tags") val tags: List<String>? = emptyList(),
    @SerializedName("description") val description: String? = "",
    @SerializedName("imageUrl") val imageUrl: String? = "",
    @SerializedName("posterUrl") val posterUrl: String? = "",
    @SerializedName("startTime") val startTime: String? = "",
    @SerializedName("endTime") val endTime: String? = "",
    @SerializedName("featured") val featured: Boolean? = false,
    @SerializedName("status") val status: String? = "upcoming",
    @SerializedName("minPrice") val minPrice: Double? = 150000.0,
    @SerializedName("available") val available: Int? = 500,
    @SerializedName("venue") val venue: RenderVenueDto? = null,
    @SerializedName("performers") val performers: List<RenderArtistDto>? = emptyList(),
    @SerializedName("tickets") val tickets: List<RenderTicketTierDto>? = emptyList()
) {
    // Chuyển đổi DTO từ Render Backend sang Domain Model Ticket của ứng dụng
    fun toDomainModel(): Ticket {
        val eventTitle = title?.ifBlank { "Sự kiện TicketSave Render" } ?: "Sự kiện TicketSave Render"
        val catName = when (category?.lowercase()) {
            "concert" -> "Concert"
            "music" -> "Ca sĩ"
            "sport" -> "Bóng đá"
            "festival" -> "Lễ hội"
            "film" -> "Rạp phim"
            "travel" -> "Du lịch"
            "culture" -> "Sự kiện"
            else -> category?.ifBlank { "Sự kiện" } ?: "Sự kiện"
        }

        val vName = venue?.name?.ifBlank { "Sân vận động / Nhà hát" } ?: "Sân vận động"
        val vCity = venue?.city?.ifBlank { "TP. Hồ Chí Minh" } ?: "TP. Hồ Chí Minh"
        val vAddr = venue?.address?.ifBlank { "" } ?: ""
        val fullLocation = if (vAddr.isNotBlank()) "$vName, $vAddr, $vCity" else "$vName, $vCity"

        val effectivePrice = minPrice ?: tickets?.firstOrNull()?.price ?: 150000.0
        // Đặt imageUrl ưu tiên, nếu rỗng thì dùng posterUrl làm ảnh dự phòng 100%
        val primaryImage = imageUrl?.ifBlank { posterUrl } ?: (posterUrl ?: "")
        val fallbackPoster = posterUrl ?: primaryImage

        val packageList = tickets?.mapIndexed { index, tier ->
            val tType = tier.type?.ifBlank { "Hạng vé ${index + 1}" } ?: "Hạng vé ${index + 1}"
            val tPrice = tier.price ?: effectivePrice
            val multiplier = if (effectivePrice > 0) tPrice / effectivePrice else 1.0
            TicketPackage(
                id = "PKG_RENDER_$index",
                name = tType,
                badgeText = tType,
                priceMultiplier = multiplier,
                perks = listOf("Vé chính hãng Render Backend", "Check-in QR nhanh tại cổng", "Vị trí đẹp")
            )
        } ?: emptyList()

        val performerNames = performers?.mapNotNull { it.name?.ifBlank { null } } ?: emptyList()
        val totalSold = tickets?.sumOf { it.sold ?: 0 } ?: 0

        return Ticket(
            id = id?.ifBlank { "RENDER_${System.currentTimeMillis()}" } ?: "RENDER_${System.currentTimeMillis()}",
            title = eventTitle,
            category = catName,
            location = fullLocation,
            date = startTime?.take(10)?.ifBlank { "18/12/2025" } ?: "18/12/2025",
            time = if ((startTime?.length ?: 0) >= 16) startTime!!.substring(11, 16) else "19:30",
            price = effectivePrice,
            originalPrice = effectivePrice * 1.25,
            rating = 4.9,
            soldCount = if (totalSold > 0) totalSold else (available ?: 200),
            description = description?.ifBlank { "Sự kiện được đồng bộ trực tiếp từ TicketSave Render Backend API." } ?: "Sự kiện được đồng bộ từ TicketSave Render Backend API.",
            imageUrl = primaryImage,
            eventUrl = fallbackPoster, // Dùng eventUrl chứa posterUrl dự phòng 100%
            customPackages = packageList, // Đồng bộ danh sách các loại/hạng vé từ Render API
            highlights = tags?.ifEmpty { null } ?: listOf(
                "Đồng bộ trực tiếp 100% từ TicketSave Render Backend API",
                "Xác thực mã QR Check-in điện tử",
                "Đặt vé bảo mật"
            ),
            organizer = performerNames.firstOrNull() ?: "TicketSave Partner",
            artistName = performerNames.firstOrNull() ?: "",
            lineup = performerNames,
            distance = "0.8 km",
            venueName = vName,
            venueCity = vCity,
            ticketStatus = if (status == "sold_out") "sold_out" else "available"
        )
    }
}

// Phân trang trả về cho GET /events (Hỗ trợ items, events, data linh hoạt)
data class RenderEventsPaginatedResponse(
    @SerializedName("total") val total: Int? = 0,
    @SerializedName("page") val page: Int? = 1,
    @SerializedName("limit") val limit: Int? = 100,
    @SerializedName("pages") val pages: Int? = 1,
    @SerializedName("items") val items: List<RenderEventDto>? = emptyList(),
    @SerializedName("events") val events: List<RenderEventDto>? = emptyList(),
    @SerializedName("data") val data: List<RenderEventDto>? = emptyList()
) {
    val allEvents: List<RenderEventDto>
        get() = (items ?: emptyList()) + (events ?: emptyList()) + (data ?: emptyList())
}

// Request Body cho POST /orders
data class RenderOrderItemDto(
    @SerializedName("ticketType") val ticketType: String = "VIP",
    @SerializedName("quantity") val quantity: Int = 1
)

data class RenderOrderRequest(
    @SerializedName("eventId") val eventId: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("items") val items: List<RenderOrderItemDto>
)

// Response Body cho POST /orders và GET /orders
data class RenderOrderResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("eventId") val eventId: String?,
    @SerializedName("eventTitle") val eventTitle: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("items") val items: List<RenderOrderItemDto>?,
    @SerializedName("total") val total: Double?,
    @SerializedName("status") val status: String?,
    @SerializedName("createdAt") val createdAt: String?
)
