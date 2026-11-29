package com.example.ticketsave.data.model

data class TicketPackage(
    val id: String,
    val name: String,
    val badgeText: String,
    val priceMultiplier: Double,
    val perks: List<String>
)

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
    val eventUrl: String = "",
    val eventReminders: List<String> = emptyList()
) {
    val discountPercent: Int
        get() = if (originalPrice > price) {
            (((originalPrice - price) / originalPrice) * 100).toInt()
        } else 0

    val defaultReminders: List<String>
        get() = if (eventReminders.isNotEmpty()) eventReminders else listOf(
            "⏰ Cổng kiểm soát vé mở cửa trước giờ diễn ra 60 phút. Vui lòng đến sớm để hoàn tất check-in.",
            "🆔 Mang theo CCCD/CMND hoặc Hộ chiếu gốc trùng khớp với thông tin tài khoản mua vé.",
            "📱 Tăng độ sáng màn hình điện thoại tối đa khi xuất trình mã QR tại cổng kiểm soát.",
            "🚫 Không mang chai thủy tinh, gậy chụp ảnh, vật sắc nhọn hay chất cấm vào khu vực sự kiện.",
            "🚗 Bãi gửi xe khán giả bố trí tại Cổng B & C của địa điểm tổ chức."
        )

    val availablePackages: List<TicketPackage>
        get() = listOf(
            TicketPackage(
                id = "PKG_STD",
                name = "Gói Standard (Phổ Thông)",
                badgeText = "Phổ Thông",
                priceMultiplier = 1.0,
                perks = listOf("Vé vào cổng tiêu chuẩn", "Check-in QR nhanh tại cổng", "Khán đài tiêu chuẩn")
            ),
            TicketPackage(
                id = "PKG_VIP",
                name = "Gói VIP Silver (Đặc Biệt)",
                badgeText = "VIP Silver",
                priceMultiplier = 1.5,
                perks = listOf("Khán đài A góc nhìn đẹp", "Lối đi ưu tiên VIP không chờ đợi", "Tặng 01 Đồ uống miễn phí")
            ),
            TicketPackage(
                id = "PKG_SVIP",
                name = "Gói SVIP Gold (Thượng Hạng)",
                badgeText = "SVIP Gold",
                priceMultiplier = 2.2,
                perks = listOf("Góc nhìn VVIP sát sân khấu/sân đấu", "Tặng Áo thun bản giới hạn & Đồ uống", "Khu vực VVIP Lounge sang trọng")
            )
        )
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
    val name: String = "Du Khách",
    val email: String = "",
    val phone: String = "",
    val address: String = "123 Đường Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh",
    val avatarEmoji: String = "👤",
    val avatarUrl: String = "",
    val memberTier: String = "Thành viên Mới",
    val isLoggedIn: Boolean = false
)

data class BookedTicket(
    val bookingId: String,
    val ticket: Ticket,
    val quantity: Int,
    val packageName: String = "Gói Standard (Phổ Thông)",
    val totalPrice: Double,
    val bookingTime: String,
    val status: String = "Đã thanh toán",
    val qrCodeData: String
)
