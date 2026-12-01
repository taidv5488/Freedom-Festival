package com.example.ticketsave.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.example.ticketsave.data.repository.TicketRepo
import com.example.ticketsave.data.repository.UserPreferencesManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TicketViewModel(
    private val repository: TicketRepo = TicketRepo()
) : ViewModel() {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Tất cả")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedLocation = MutableStateFlow("Hà Nội")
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

    private val _favoriteTickets = MutableStateFlow<List<Ticket>>(repository.getFavoriteTickets())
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

    private val _language = MutableStateFlow("Tiếng Việt")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _bookingMessage = MutableStateFlow<String?>(null)
    val bookingMessage: StateFlow<String?> = _bookingMessage.asStateFlow()

    val categories: List<String> = repository.getCategories()

    init {
        fetchFcmToken()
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

    fun loadSavedDataFromFirebaseAndLocal(context: Context) {
        val userEmail = _user.value.email
        val (savedThemeId, savedWallpaperUrl) = UserPreferencesManager(context).getBackgroundTheme()
        _backgroundThemeId.value = savedThemeId
        _backgroundWallpaperUrl.value = savedWallpaperUrl
        _isDarkMode.value = UserPreferencesManager(context).getDarkMode()

        repository.loadSavedUserDataFromFirebaseAndLocal(
            context = context,
            userEmail = userEmail,
            onUserLoaded = { loadedUser ->
                _user.value = loadedUser
            },
            onDataUpdated = {
                filterTickets()
                _favoriteTickets.value = repository.getFavoriteTickets()
                _bookedTickets.value = repository.getBookedTickets(context)
            }
        )
        filterTickets()
        _favoriteTickets.value = repository.getFavoriteTickets()
        _bookedTickets.value = repository.getBookedTickets(context)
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

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        filterTickets()
    }

    fun onCategorySelected(category: String) {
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

    fun toggleDarkMode(context: Context, enabled: Boolean) {
        _isDarkMode.value = enabled
        try {
            UserPreferencesManager(context).saveDarkMode(enabled)
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        val userEmail = _user.value.email
        repository.toggleFavorite(context, ticket.id, userEmail)
        filterTickets()
        _favoriteTickets.value = repository.getFavoriteTickets()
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
        val newBooking = repository.bookTicket(context, ticket, quantity, packageName, totalPrice)
        _bookedTickets.value = repository.getBookedTickets()
        _bookingMessage.value = "Đặt vé '${ticket.title}' ($packageName) thành công!"
        return newBooking
    }

    fun cancelBooking(bookingId: String): BookedTicket? {
        val cancelled = repository.cancelBooking(bookingId) ?: return null
        _bookedTickets.value = repository.getBookedTickets()
        return cancelled
    }

    fun checkUserSession() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val name = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "Người dùng TicketSave"
            val email = currentUser.email ?: ""
            val newUser = User(name = name, email = email, isLoggedIn = true)
            _user.value = newUser
            repository.syncUserToFirestore(user = newUser)
        }
    }

    fun loginUser(name: String, email: String) {
        val newUser = User(name = name, email = email, isLoggedIn = true)
        _user.value = newUser
        repository.syncUserToFirestore(user = newUser)
    }

    fun logoutUser() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _user.value = _user.value.copy(isLoggedIn = false)
    }

    fun updateUserProfile(context: Context? = null, name: String, phone: String, avatarEmoji: String, avatarUrl: String = "") {
        val updatedUser = _user.value.copy(name = name, phone = phone, avatarEmoji = avatarEmoji, avatarUrl = avatarUrl)
        _user.value = updatedUser
        repository.syncUserToFirestore(context, updatedUser)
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
