package com.example.ticketsave.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.example.ticketsave.data.repository.TicketRepo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ViewModel trung tâm quản lý toàn bộ trạng thái dữ liệu (StateFlow) và logic nghiệp vụ ứng dụng
class TicketViewModel(
    private val repository: TicketRepo = TicketRepo()
) : ViewModel() {

    // Instance Firebase Authentication để kiểm tra phiên làm việc
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    // Quản lý từ khóa tìm kiếm sự kiện
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Quản lý danh mục sự kiện đang chọn
    private val _selectedCategory = MutableStateFlow("Tất cả")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Quản lý vị trí thành phố người dùng chọn
    private val _selectedLocation = MutableStateFlow("Hà Nội")
    val selectedLocation: StateFlow<String> = _selectedLocation.asStateFlow()

    // Quản lý trạng thái Giao diện Tối/Sáng (Dark Mode)
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Danh sách vé sự kiện được lọc hiển thị
    private val _tickets = MutableStateFlow<List<Ticket>>(repository.getTickets())
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()

    // Danh sách nghệ sĩ nổi bật
    private val _artists = MutableStateFlow<List<Artist>>(repository.getArtists())
    val artists: StateFlow<List<Artist>> = _artists.asStateFlow()

    // Danh sách các vé yêu thích của người dùng
    private val _favoriteTickets = MutableStateFlow<List<Ticket>>(repository.getFavoriteTickets())
    val favoriteTickets: StateFlow<List<Ticket>> = _favoriteTickets.asStateFlow()

    // Vé đang được chọn để xem chi tiết
    private val _selectedTicket = MutableStateFlow<Ticket?>(null)
    val selectedTicket: StateFlow<Ticket?> = _selectedTicket.asStateFlow()

    // Danh sách đơn vé người dùng đã mua thành công
    private val _bookedTickets = MutableStateFlow<List<BookedTicket>>(emptyList())
    val bookedTickets: StateFlow<List<BookedTicket>> = _bookedTickets.asStateFlow()

    // Mã token Firebase Cloud Messaging (FCM) nhận thông báo
    private val _fcmToken = MutableStateFlow("Đang lấy token...")
    val fcmToken: StateFlow<String> = _fcmToken.asStateFlow()

    // Thông tin tài khoản người dùng hiện tại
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

    // Ngôn ngữ ứng dụng đang sử dụng
    private val _language = MutableStateFlow("Tiếng Việt")
    val language: StateFlow<String> = _language.asStateFlow()

    // Thông báo đặt vé thành công
    private val _bookingMessage = MutableStateFlow<String?>(null)
    val bookingMessage: StateFlow<String?> = _bookingMessage.asStateFlow()

    // Danh sách danh mục cố định từ Repository
    val categories: List<String> = repository.getCategories()

    init {
        fetchFcmToken()
        loadDataFromRemoteApi()
    }

    // Tải dữ liệu từ mạng REST API khi khởi tạo
    private fun loadDataFromRemoteApi() {
        viewModelScope.launch {
            repository.fetchTicketsFromApi()
            repository.fetchArtistsFromApi()
            filterTickets()
            _artists.value = repository.getArtists()
        }
    }

    // Nhận mã Token FCM để gửi thông báo đẩy
    fun fetchFcmToken() {
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful && !task.result.isNullOrBlank()) {
                    _fcmToken.value = task.result
                } else {
                    val errMsg = task.exception?.localizedMessage ?: "Cần kết nối mạng hoặc Google Play Services"
                    _fcmToken.value = "Lỗi lấy token: $errMsg"
                }
            }
        } catch (e: Exception) {
            _fcmToken.value = "Chưa kết nối Firebase: ${e.localizedMessage}"
        }
    }

    // Thay đổi từ khóa tìm kiếm và lọc danh sách vé ngay lập tức
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        filterTickets()
    }

    // Chọn danh mục sự kiện và lọc lại danh sách vé
    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        filterTickets()
    }

    // Thay đổi vị trí khu vực người dùng chọn
    fun setLocation(location: String) {
        _selectedLocation.value = location
        filterTickets()
    }

    // Bật/tắt chế độ tối (Dark Mode)
    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Bật/tắt theo dõi nghệ sĩ
    fun toggleTrackArtist(artistId: String) {
        repository.toggleTrackArtist(artistId)
        _artists.value = repository.getArtists()
    }

    // Thêm đánh giá nhận xét mới cho vé và đồng bộ lên Firebase Cloud
    fun addReviewToTicket(ticketId: String, rating: Double, comment: String) {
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
        repository.addReviewToTicket(ticketId, review)
        filterTickets()
        if (_selectedTicket.value?.id == ticketId) {
            _selectedTicket.value = repository.getTicketById(ticketId)
        }
    }

    // Kiểm tra tên địa điểm vé có trùng khớp với khu vực người dùng chọn hay không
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

    // Lọc danh sách vé theo từ khóa, danh mục và sắp xếp theo vị trí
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

    // Bật/tắt yêu thích vé sự kiện
    fun toggleFavorite(ticket: Ticket) {
        repository.toggleFavorite(ticket.id)
        filterTickets()
        _favoriteTickets.value = repository.getFavoriteTickets()
        if (_selectedTicket.value?.id == ticket.id) {
            _selectedTicket.value = repository.getTicketById(ticket.id)
        }
    }

    // Chọn vé để xem màn hình chi tiết
    fun selectTicket(ticket: Ticket?) {
        _selectedTicket.value = ticket?.let { repository.getTicketById(it.id) }
    }

    // Chọn vé xem chi tiết dựa vào mã ID vé
    fun selectTicketById(ticketId: String) {
        val ticket = repository.getTicketById(ticketId)
        _selectedTicket.value = ticket
    }

    // Thực hiện đặt mua vé, lưu đơn hàng và tạo mã QR Check-in
    fun bookTicket(
        ticket: Ticket,
        quantity: Int,
        packageName: String = "Gói Standard (Phổ Thông)",
        totalPrice: Double = ticket.price * quantity
    ): BookedTicket {
        val newBooking = repository.bookTicket(ticket, quantity, packageName, totalPrice)
        _bookedTickets.value = repository.getBookedTickets()
        _bookingMessage.value = "Đặt vé '${ticket.title}' ($packageName) thành công!"
        return newBooking
    }

    // Kiểm tra phiên đăng nhập hiện tại từ Firebase Auth
    fun checkUserSession() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val name = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Người dùng TicketSave"
            val email = currentUser.email ?: ""
            val newUser = User(name = name, email = email, isLoggedIn = true)
            _user.value = newUser
            repository.syncUserToFirestore(newUser)
        }
    }

    // Cập nhật trạng thái người dùng khi đăng nhập thành công
    fun loginUser(name: String, email: String) {
        val newUser = User(name = name, email = email, isLoggedIn = true)
        _user.value = newUser
        repository.syncUserToFirestore(newUser)
    }

    // Đăng xuất tài khoản người dùng
    fun logoutUser() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _user.value = _user.value.copy(isLoggedIn = false)
    }

    // Cập nhật thông tin hồ sơ cá nhân và đồng bộ lên Firebase
    fun updateUserProfile(name: String, phone: String, avatarEmoji: String, avatarUrl: String = "") {
        val updatedUser = _user.value.copy(name = name, phone = phone, avatarEmoji = avatarEmoji, avatarUrl = avatarUrl)
        _user.value = updatedUser
        repository.syncUserToFirestore(updatedUser)
    }

    // Cập nhật địa chỉ nhận vé/quà tặng của người dùng
    fun updateUserAddress(address: String) {
        val updatedUser = _user.value.copy(address = address)
        _user.value = updatedUser
        repository.syncUserToFirestore(updatedUser)
    }

    // Thiết lập ngôn ngữ giao diện ứng dụng
    fun setLanguage(lang: String) {
        _language.value = lang
    }

    // Xóa thông báo đặt vé
    fun clearBookingMessage() {
        _bookingMessage.value = null
    }
}
