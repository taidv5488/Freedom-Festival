package com.example.ticketsave.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.example.ticketsave.data.repository.TicketRepo
import com.example.ticketsave.data.repository.UserPreferencesManager
import com.example.ticketsave.utils.TicketNotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SystemNotification(
    val id: String = "NOTIF_" + System.currentTimeMillis(),
    val title: String,
    val message: String,
    val time: String,
    val type: String = "BOOKING",
    val isRead: Boolean = false
)

class TicketViewModel(
    private val repository: TicketRepo = TicketRepo()
) : ViewModel() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Tất cả")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedLocation = MutableStateFlow("Tất cả địa điểm")
    val selectedLocation: StateFlow<String> = _selectedLocation.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _backgroundThemeId = MutableStateFlow("THEME_DEFAULT")
    val backgroundThemeId: StateFlow<String> = _backgroundThemeId.asStateFlow()

    private val _backgroundWallpaperUrl = MutableStateFlow("")
    val backgroundWallpaperUrl: StateFlow<String> = _backgroundWallpaperUrl.asStateFlow()

    private val _tickets = MutableStateFlow<List<Ticket>>(repository.getTickets())
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()

    private val _artists = MutableStateFlow<List<Artist>>(repository.getArtists())
    val artists: StateFlow<List<Artist>> = _artists.asStateFlow()

    private val _favoriteTickets = MutableStateFlow<List<Ticket>>(emptyList())
    val favoriteTickets: StateFlow<List<Ticket>> = _favoriteTickets.asStateFlow()

    private val _selectedTicket = MutableStateFlow<Ticket?>(null)
    val selectedTicket: StateFlow<Ticket?> = _selectedTicket.asStateFlow()

    private val _bookedTickets = MutableStateFlow<List<BookedTicket>>(emptyList())
    val bookedTickets: StateFlow<List<BookedTicket>> = _bookedTickets.asStateFlow()

    private val _fcmToken = MutableStateFlow("Đang lấy token...")
    val fcmToken: StateFlow<String> = _fcmToken.asStateFlow()

    private val _user = MutableStateFlow(
        auth.currentUser?.let { currentUser ->
            User(
                name = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Người dùng TicketSave",
                email = currentUser.email ?: "",
                isLoggedIn = true
            )
        } ?: User()
    )
    val user: StateFlow<User> = _user.asStateFlow()

    private val _notifications = MutableStateFlow<List<SystemNotification>>(
        listOf(
            SystemNotification(
                id = "NOTIF_INIT_01",
                title = "🔥 Ưu Đãi Giảm 50K Từ TicketSave",
                message = "Nhập mã TICKETSAVE50K giảm trực tiếp 50.000đ khi mua vé Concert âm nhạc & Bóng đá V-League tuần này!",
                time = "Vừa xong",
                type = "PROMO",
                isRead = false
            ),
            SystemNotification(
                id = "NOTIF_INIT_02",
                title = "⚽ Ngoại Hạng Anh & V-League Live",
                message = "Các trận cầu đinh Arsenal vs Chelsea và Hà Nội FC vs TPHCM FC đã chính thức mở bán vé khán đài A, B, VIP.",
                time = "Hôm nay",
                type = "SPORTS",
                isRead = false
            )
        )
    )
    val notifications: StateFlow<List<SystemNotification>> = _notifications.asStateFlow()

    private val _language = MutableStateFlow("Tiếng Việt")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _bookingMessage = MutableStateFlow<String?>(null)
    val bookingMessage: StateFlow<String?> = _bookingMessage.asStateFlow()

    val categories: List<String> = repository.getCategories()

    init {
        fetchFcmToken()
        _tickets.value = repository.getTickets()
        loadDataFromRemoteApi()
    }

    private fun loadDataFromRemoteApi() {
        viewModelScope.launch {
            val loaded = repository.fetchTicketsFromApi()
            repository.fetchArtistsFromApi()
            if (loaded.isNotEmpty()) {
                _tickets.value = loaded
            }
            filterTickets()
            _artists.value = repository.getArtists()
        }
    }

    fun addNotification(title: String, message: String, type: String = "SYSTEM") {
        val dateFormat = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault())
        val newNotif = SystemNotification(
            title = title,
            message = message,
            time = dateFormat.format(Date()),
            type = type,
            isRead = false
        )
        _notifications.value = listOf(newNotif) + _notifications.value
    }

    fun markAllNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun loadSavedDataFromFirebaseAndLocal(context: Context) {
        val currentUser = _user.value
        val (savedThemeId, savedWallpaperUrl) = UserPreferencesManager(context).getBackgroundTheme()
        _backgroundThemeId.value = savedThemeId
        _backgroundWallpaperUrl.value = savedWallpaperUrl

        if (!currentUser.isLoggedIn || currentUser.email.isBlank()) {
            _favoriteTickets.value = emptyList()
            _bookedTickets.value = emptyList()
            filterTickets()
            return
        }

        val userEmail = currentUser.email
        repository.loadSavedUserDataFromFirebaseAndLocal(
            context = context,
            userEmail = userEmail,
            onUserLoaded = { loadedUser ->
                _user.value = loadedUser
            },
            onDataUpdated = {
                filterTickets()
                _favoriteTickets.value = repository.getFavoriteTickets(isLoggedIn = true)
                _bookedTickets.value = repository.getBookedTickets(context, isLoggedIn = true)
            }
        )
        filterTickets()
        _favoriteTickets.value = repository.getFavoriteTickets(isLoggedIn = true)
        _bookedTickets.value = repository.getBookedTickets(context, isLoggedIn = true)
    }

    fun setBackgroundTheme(context: Context, themeId: String, wallpaperUrl: String = "") {
        _backgroundThemeId.value = themeId
        _backgroundWallpaperUrl.value = wallpaperUrl
        try {
            UserPreferencesManager(context).saveBackgroundTheme(themeId, wallpaperUrl)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun fetchFcmToken() {
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful && !task.result.isNullOrBlank()) {
                    val token = task.result
                    _fcmToken.value = token
                } else {
                    val errMsg = task.exception?.localizedMessage ?: "Cần kết nối mạng hoặc Google Play Services"
                    _fcmToken.value = "Lỗi lấy token: $errMsg"
                }
            }
        } catch (e: Exception) {
            _fcmToken.value = "Chưa kết nối Firebase: ${e.localizedMessage}"
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        filterTickets()
    }

    fun onCategorySelected(category: String) {
        _searchQuery.value = ""
        _selectedCategory.value = category
        filterTickets()
    }

    fun setLocation(location: String) {
        _selectedLocation.value = location
        filterTickets()
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun toggleTrackArtist(artistId: String) {
        repository.toggleTrackArtist(artistId)
        _artists.value = repository.getArtists()
    }

    fun addReviewToTicket(context: Context? = null, ticketId: String, rating: Double, comment: String) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        val review = TicketReview(
            reviewId = "rev_" + System.currentTimeMillis(),
            userName = _user.value.name.ifBlank { "Khán giả TicketSave" },
            userAvatar = _user.value.avatarEmoji,
            rating = rating,
            date = todayStr,
            comment = comment
        )
        repository.addReviewToTicket(context, ticketId, review)
        filterTickets()
        if (_selectedTicket.value?.id == ticketId) {
            _selectedTicket.value = repository.getTicketById(ticketId, context)
        }
    }

    fun isLocationMatch(ticketLocation: String, selectedLoc: String): Boolean {
        if (selectedLoc.isBlank() || selectedLoc == "Tất cả địa điểm") return true
        val normTicketLoc = ticketLocation.lowercase()
        val normSel = selectedLoc.lowercase()

        // HCM / TPHCM / Sài Gòn
        val isHcmSelected = normSel.contains("hcm") || normSel.contains("hồ chí minh") || normSel.contains("sài gòn")
        val isTicketHcm = normTicketLoc.contains("hcm") || normTicketLoc.contains("hồ chí minh") || normTicketLoc.contains("tphcm") || normTicketLoc.contains("quận")
        if (isHcmSelected && isTicketHcm) return true

        // Hà Nội / Mỹ Đình / Hàng Đẫy / Quần Ngựa
        val isHanoiSelected = normSel.contains("hà nội") || normSel.contains("hn") || normSel.contains("mỹ đình")
        val isTicketHanoi = normTicketLoc.contains("hà nội") || normTicketLoc.contains("mỹ đình") || normTicketLoc.contains("hàng đẫy") || normTicketLoc.contains("quần ngựa")
        if (isHanoiSelected && isTicketHanoi) return true

        return normTicketLoc.contains(normSel) || normSel.contains(normTicketLoc)
    }

    private fun filterTickets() {
        val q = _searchQuery.value.trim()
        val cat = if (q.isNotBlank()) "Tất cả" else _selectedCategory.value

        var list = repository.getTickets(
            query = q,
            category = cat
        )
        val loc = _selectedLocation.value
        if (loc.isNotBlank() && loc != "Tất cả địa điểm") {
            list = list.sortedByDescending { ticket ->
                isLocationMatch(ticket.location, loc)
            }
        }
        _tickets.value = list
    }

    fun toggleFavorite(ticket: Ticket, context: Context? = null) {
        val currentUser = _user.value
        if (!currentUser.isLoggedIn) return
        val userEmail = currentUser.email
        repository.toggleFavorite(context, ticket.id, userEmail)
        filterTickets()
        _favoriteTickets.value = repository.getFavoriteTickets(isLoggedIn = true)
        if (_selectedTicket.value?.id == ticket.id) {
            _selectedTicket.value = repository.getTicketById(ticket.id)
        }
    }

    fun selectTicket(ticket: Ticket?) {
        _selectedTicket.value = ticket?.let { repository.getTicketById(it.id) }
    }

    fun selectTicketById(ticketId: String) {
        val ticket = repository.getTicketById(ticketId)
        _selectedTicket.value = ticket
    }

    fun bookTicket(
        context: Context,
        ticket: Ticket,
        quantity: Int,
        packageName: String = "Gói Standard (Phổ Thông)",
        totalPrice: Double = ticket.price * quantity
    ): BookedTicket {
        val currentUser = _user.value
        val newBooking = repository.bookTicket(context, ticket, quantity, packageName, totalPrice)
        _bookedTickets.value = repository.getBookedTickets(context, isLoggedIn = currentUser.isLoggedIn)
        _bookingMessage.value = "Đặt vé '${ticket.title}' ($packageName) thành công!"

        // 1. Tự động tạo Thông Báo Hệ Thống (Trong app)
        addNotification(
            title = "🎟️ Đặt vé thành công - ${newBooking.bookingId}",
            message = "Đơn vé cho '${ticket.title}' ($packageName, $quantity vé) đã thanh toán thành công. Mã QR Check-in điện tử đã sẵn sàng!",
            type = "BOOKING"
        )

        // 2. Phát Thông Báo Thanh Trạng Thái Điện Thoại Android (Heads-up Status Bar Notification)
        try {
            TicketNotificationHelper.show(
                context = context,
                title = "🎟️ Đặt vé thành công - ${newBooking.bookingId}",
                message = "Đơn vé cho '${ticket.title}' ($packageName) đã được thanh toán và lưu vào Ví Vé!",
                notificationId = System.currentTimeMillis().toInt()
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return newBooking
    }

    fun cancelBooking(bookingId: String): BookedTicket? {
        val cancelled = repository.cancelBooking(bookingId) ?: return null
        _bookedTickets.value = repository.getBookedTickets(isLoggedIn = _user.value.isLoggedIn)
        return cancelled
    }

    fun checkUserSession() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val name = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Người dùng TicketSave"
            val email = currentUser.email ?: ""
            val newUser = User(name = name, email = email, isLoggedIn = true)
            _user.value = newUser
        }
    }

    fun loginUser(name: String, email: String, context: Context? = null) {
        val savedUser = context?.let { UserPreferencesManager(it).getUserProfile(email) }
            ?: _user.value.takeIf { it.email.equals(email, ignoreCase = true) }
            ?: User()
        val newUser = savedUser.copy(name = name, email = email, isLoggedIn = true)
        _user.value = newUser
        context?.let { UserPreferencesManager(it).saveUserProfile(newUser) }

        // 1. Tự động tạo Thông Báo Hệ Thống (Trong app)
        addNotification(
            title = "👤 Đăng nhập tài khoản thành công",
            message = "Chào mừng $name ($email) quay trở lại với ứng dụng TicketSave Platform!",
            type = "LOGIN"
        )

        // 2. Phát Thông Báo Thanh Trạng Thái Điện Thoại Android (Heads-up Status Bar Notification)
        if (context != null) {
            try {
                TicketNotificationHelper.show(
                    context = context,
                    title = "👤 Đăng nhập thành công",
                    message = "Chào mừng $name ($email) quay trở lại với ứng dụng TicketSave!",
                    notificationId = System.currentTimeMillis().toInt()
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun logoutUser() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _user.value = User()
        _favoriteTickets.value = emptyList()
        _bookedTickets.value = emptyList()
        repository.clearFavoriteIds()
        filterTickets()
    }

    fun updateUserProfile(context: Context? = null, name: String, phone: String, avatarEmoji: String, avatarUrl: String = "") {
        val persistentAvatarUrl = context?.let { persistAvatar(it, avatarUrl) } ?: avatarUrl
        val updatedUser = _user.value.copy(name = name, phone = phone, avatarEmoji = avatarEmoji, avatarUrl = persistentAvatarUrl)
        _user.value = updatedUser
        repository.syncUserToFirestore(context, updatedUser)
    }

    private fun persistAvatar(context: Context, avatarUrl: String): String {
        if (avatarUrl.isBlank() || avatarUrl.startsWith("https://") || avatarUrl.startsWith("http://")) {
            return avatarUrl
        }

        return try {
            val avatarDir = File(context.filesDir, "avatars").apply { mkdirs() }
            val accountKey = _user.value.email.lowercase(Locale.ROOT)
                .replace(Regex("[^a-z0-9]"), "_").ifBlank { "user" }
            val destination = File(avatarDir, "$accountKey.jpg")
            val uri = Uri.parse(avatarUrl)
            val input = if (uri.scheme == "content") {
                context.contentResolver.openInputStream(uri)
            } else {
                val source = if (uri.scheme == "file") File(uri.path ?: "") else File(avatarUrl)
                source.inputStream()
            } ?: return avatarUrl

            input.use { source ->
                FileOutputStream(destination).use { output -> source.copyTo(output) }
            }
            Uri.fromFile(destination).toString()
        } catch (_: Exception) {
            avatarUrl
        }
    }

    fun updateUserAddress(context: Context? = null, address: String) {
        val updatedUser = _user.value.copy(address = address)
        _user.value = updatedUser
        repository.syncUserToFirestore(context, updatedUser)
    }

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    fun clearBookingMessage() {
        _bookingMessage.value = null
    }
}
