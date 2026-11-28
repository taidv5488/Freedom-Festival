package com.example.ticketsave.data.model

data class Ticket(
    val id: String,
    val title: String,
    val category: String,
    val location: String,
    val date: String,
    val time: String,
    val price: Double,
    val originalPrice: Double,
    val imageUrl: String = "",
    val rating: Double = 4.8,
    val soldCount: Int = 120,
    val description: String,
    val highlights: List<String> = emptyList(),
    val organizer: String = "TicketSave Official",
    val distance: String = "0.5 km",
    val isFavorite: Boolean = false,
    val artistName: String = "",
    val artistAvatar: String = "🎤",
    val trackerCount: Int = 25000,
    val lineup: List<String> = emptyList(),
    val venueName: String = "",
    val venueCity: String = "Hà Nội",
    val ticketStatus: String = "available",
    val ticketUrl: String = "",
    val eventUrl: String = ""
) {
    val discountPercent: Int
        get() = if (originalPrice > price) {
            (((originalPrice - price) / originalPrice) * 100).toInt()
        } else 0
}

data class Artist(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val genre: String,
    val trackerCount: Int,
    val upcomingEventsCount: Int,
    val isTracking: Boolean = false,
    val artistUrl: String = ""
)

data class User(
    val name: String = "Nguyễn Văn A",
    val email: String = "nguyenvana@example.com",
    val phone: String = "0987654321",
    val avatarEmoji: String = "👤",
    val avatarUrl: String = "",
    val memberTier: String = "Thành viên Vàng",
    val isLoggedIn: Boolean = true
)

data class BookedTicket(
    val bookingId: String,
    val ticket: Ticket,
    val quantity: Int,
    val totalPrice: Double,
    val bookingTime: String,
    val status: String = "Đã thanh toán",
    val qrCodeData: String
)
