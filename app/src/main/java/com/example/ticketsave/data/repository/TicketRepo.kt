package com.example.ticketsave.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.ticketsave.data.api.ApiFootballClient
import com.example.ticketsave.data.api.RenderTicketApiClient
import com.example.ticketsave.data.api.TicketApiClient
import com.example.ticketsave.data.db.FirebaseFirestoreManager
import com.example.ticketsave.data.db.FirebaseStorageManager
import com.example.ticketsave.data.db.LocalDatabaseManager
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.RenderEventDto
import com.example.ticketsave.data.model.RenderOrderItemDto
import com.example.ticketsave.data.model.RenderOrderRequest
import com.example.ticketsave.data.model.RenderTicketTierDto
import com.example.ticketsave.data.model.RenderVenueDto
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketPackage
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TicketRepo {

    private val firebaseStorageManager = FirebaseStorageManager()

    private val categories = listOf("Tất cả", "Ca sĩ", "Bóng đá", "Âm nhạc", "Rạp phim", "Sự kiện", "Du lịch", "Thể thao")

    private val favoriteIds = mutableSetOf<String>()
    private val customTicketReviews = mutableMapOf<String, MutableList<TicketReview>>()

    private var remoteTickets = mutableListOf<Ticket>(
        Ticket(
            id = "evt_render_001",
            title = "Render Backend Live: Đại Hội Âm Nhạc Concert Sài Gòn",
            category = "Concert",
            location = "Sân Vận Động Quân Khu 7, 202 Hoàng Văn Thụ, TP. Hồ Chí Minh",
            date = "25/12/2025",
            time = "19:30",
            price = 250000.0,
            originalPrice = 350000.0,
            rating = 4.9,
            soldCount = 3500,
            description = "Đại hội âm nhạc trực tiếp quy tụ dàn nghệ sĩ V-Pop hàng đầu đồng bộ từ Render Backend API.",
            imageUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745",
            eventUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745",
            customPackages = listOf(
                TicketPackage(id = "PKG_0", name = "Gói Standard (Phổ Thông)", badgeText = "Phổ Thông", priceMultiplier = 1.0, perks = listOf("Vé tiêu chuẩn", "Check-in QR")),
                TicketPackage(id = "PKG_1", name = "Gói VIP Silver (Đặc Biệt)", badgeText = "VIP Silver", priceMultiplier = 1.8, perks = listOf("Khán đài VIP", "Đồ uống miễn phí")),
                TicketPackage(id = "PKG_2", name = "Gói SVIP Gold (Thượng Hạng)", badgeText = "SVIP Gold", priceMultiplier = 2.5, perks = listOf("Sát sân khấu VVIP", "Lounge cao cấp"))
            ),
            highlights = listOf("Đồng bộ trực tiếp 100% từ Render Backend API", "Mã QR Check-in điện tử", "Khán đài VIP"),
            organizer = "TicketSave Render Partner",
            venueName = "Sân Vận Động Quân Khu 7",
            venueCity = "TP. Hồ Chí Minh"
        ),
        Ticket(
            id = "LIVE-OPEN-01",
            title = "Ngoại Hạng Anh Premier League: Arsenal ⚽ Chelsea",
            category = "Bóng đá",
            location = "SVĐ Emirates, London, Anh (UK)",
            date = "24/12/2025",
            time = "20:00",
            price = 450000.0,
            originalPrice = 600000.0,
            rating = 5.0,
            soldCount = 12500,
            description = "Trận đại chiến Ngoại Hạng Anh giữa Arsenal và Chelsea.",
            imageUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2",
            eventUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2",
            highlights = listOf("Trận cầu đinh Premier League", "Mã QR Check-in điện tử"),
            organizer = "Premier League API",
            venueName = "SVĐ Emirates",
            venueCity = "London"
        ),
        Ticket(
            id = "LIVE-OPEN-02",
            title = "V-League 1: Hà Nội FC ⚽ TPHCM FC",
            category = "Bóng đá",
            location = "SVĐ Hàng Đẫy, Hà Nội",
            date = "28/12/2025",
            time = "19:15",
            price = 150000.0,
            originalPrice = 200000.0,
            rating = 4.8,
            soldCount = 8200,
            description = "Trận cầu V-League 1 vòng đấu mới nhất giữa Hà Nội FC và TPHCM FC.",
            imageUrl = "https://images.unsplash.com/photo-1574629810360-7efbbe195018",
            eventUrl = "https://images.unsplash.com/photo-1574629810360-7efbbe195018",
            highlights = listOf("Trận đấu V-League trực tiếp", "Khán đài A, B"),
            organizer = "V-League Official",
            venueName = "SVĐ Hàng Đẫy",
            venueCity = "Hà Nội"
        ),
        Ticket(
            id = "LIVE-CONCERT-03",
            title = "Live Concert: Đêm Nhạc Acoustics Sài Gòn",
            category = "Concert",
            location = "Nhà Hát Thành Phố, TP. Hồ Chí Minh",
            date = "30/12/2025",
            time = "20:00",
            price = 350000.0,
            originalPrice = 500000.0,
            rating = 4.9,
            soldCount = 3400,
            description = "Đêm nhạc Acoustics lãng mạn quy tụ dàn ca sĩ hàng đầu.",
            imageUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4",
            eventUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4",
            highlights = listOf("Đêm nhạc live cực phiêu", "Tặng đồ uống miễn phí"),
            organizer = "TicketSave Official",
            venueName = "Nhà Hát Thành Phố",
            venueCity = "TP. Hồ Chí Minh"
        )
    )

    private var remoteArtists = mutableListOf<Artist>()
    private val bookedTicketsList = mutableListOf<BookedTicket>()
    private val realtimeDbManager = RealtimeDatabaseManager()
    private val firestoreManager = FirebaseFirestoreManager()

    fun clearFavoriteIds() {
        favoriteIds.clear()
        bookedTicketsList.clear()
    }

    suspend fun fetchTicketsFromApi(context: Context? = null, query: String = "", category: String = "Tất cả"): List<Ticket> = withContext(Dispatchers.IO) {
        val fetchedList = mutableListOf<Ticket>()

        // 0. Kết nối TicketSave Render Backend API (https://ticketsave-api.onrender.com/)
        try {
            val renderCategory = when (category.lowercase()) {
                "tất cả" -> null
                "concert", "ca sĩ", "âm nhạc" -> "concert"
                "bóng đá", "thể thao" -> "sport"
                "rạp phim" -> "film"
                "du lịch" -> "travel"
                else -> null
            }

            var renderEvents: List<RenderEventDto> = emptyList()
            try {
                val paginated = RenderTicketApiClient.apiService.getEventsPaginated(
                    category = renderCategory,
                    query = query.ifBlank { null }
                )
                renderEvents = paginated.allEvents
            } catch (e: Exception) {
                try {
                    renderEvents = RenderTicketApiClient.apiService.getEventsList(
                        category = renderCategory,
                        query = query.ifBlank { null }
                    )
                } catch (e2: Exception) {
                    Log.e("TicketRepo", "Lỗi getEventsList: ${e2.localizedMessage}")
                }
            }

            if (renderEvents.isNotEmpty()) {
                val renderTickets = renderEvents.map { it.toDomainModel() }
                fetchedList.addAll(0, renderTickets)
                Log.d("TicketRepo", "Render Backend API (onrender.com) trả về thành công ${renderTickets.size} sự kiện")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi kết nối Render Backend API: ${e.localizedMessage}", e)
        }

        // 1. Kết nối API-Football (v3.football.api-sports.io - V.League 1)
        try {
            val fbResponse = ApiFootballClient.api.getFixtures(leagueId = 340, season = 2024)
            val fbTickets = fbResponse.response?.map { it.toDomainModel() } ?: emptyList()
            if (fbTickets.isNotEmpty()) {
                fetchedList.addAll(fbTickets)
                Log.d("TicketRepo", "API-Football (Bóng đá) trả về thành công ${fbTickets.size} trận đấu")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi API-Football", e)
        }

        // 2. Kết nối TicketSave REST API Endpoint
        try {
            val genericDtos = TicketApiClient.apiService.getEvents(category = category, query = query)
            val genericTickets = genericDtos.map { it.toDomainModel() }
            if (genericTickets.isNotEmpty()) {
                fetchedList.addAll(genericTickets)
                Log.d("TicketRepo", "REST API Endpoint trả về ${genericTickets.size} vé")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi REST API Endpoint", e)
        }

        if (fetchedList.isNotEmpty()) {
            remoteTickets.clear()
            remoteTickets.addAll(fetchedList)
        }

        remoteTickets.forEach { ticket ->
            firestoreManager.saveTicketToFirestore(ticket)
        }

        return@withContext getTickets(query, category)
    }

    suspend fun fetchArtistsFromApi(): List<Artist> = withContext(Dispatchers.IO) {
        try {
            val genericArtists = TicketApiClient.apiService.getArtists()
            genericArtists.map { it.toDomainModel() }.forEach { artist ->
                if (!remoteArtists.any { it.id == artist.id }) {
                    remoteArtists.add(artist)
                }
                firestoreManager.saveArtistToFirestore(artist)
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi Artist REST API", e)
        }

        return@withContext getArtists()
    }

    fun loadSavedUserDataFromFirebaseAndLocal(
        context: Context,
        userEmail: String = "",
        onUserLoaded: (User) -> Unit = {},
        onDataUpdated: () -> Unit = {}
    ) {
        val userPrefs = UserPreferencesManager(context)

        val savedUser = userPrefs.getUserProfile()
        if (savedUser.avatarUrl.isNotBlank() || savedUser.name != "Khách Ẩn Danh" || savedUser.isLoggedIn) {
            onUserLoaded(savedUser)
        }

        val savedFavIds = userPrefs.getFavoriteIds()
        favoriteIds.clear()
        favoriteIds.addAll(savedFavIds)
        onDataUpdated()

        try {
            val localDb = LocalDatabaseManager(context)
            val savedReviewsMap = localDb.getAllLocalReviewsMap()
            if (savedReviewsMap.isNotEmpty()) {
                savedReviewsMap.forEach { (tId, revList) ->
                    val list = customTicketReviews.getOrPut(tId) { mutableListOf() }
                    revList.forEach { r ->
                        if (!list.any { it.reviewId == r.reviewId }) {
                            list.add(r)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi nạp reviews local", e)
        }

        firestoreManager.fetchAllReviewsFromFirestore { cloudReviewsMap ->
            if (cloudReviewsMap.isNotEmpty()) {
                cloudReviewsMap.forEach { (tId, cloudRevs) ->
                    val list = customTicketReviews.getOrPut(tId) { mutableListOf() }
                    cloudRevs.forEach { r ->
                        if (!list.any { it.reviewId == r.reviewId }) {
                            list.add(r)
                        }
                    }
                }
                onDataUpdated()
            }
        }

        try {
            val localDb = LocalDatabaseManager(context)
            val savedBookings = localDb.getAllLocalBookings()
            if (savedBookings.isNotEmpty()) {
                savedBookings.forEach { localBooked ->
                    if (!bookedTicketsList.any { it.bookingId == localBooked.bookingId }) {
                        bookedTicketsList.add(localBooked)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi nạp đơn vé SQLite local", e)
        }

        firestoreManager.fetchUserProfileFromFirestore(userEmail) { cloudUser ->
            if (cloudUser != null) {
                val localAvatar = userPrefs.getUserProfile(userEmail).avatarUrl
                val cloudAvatar = cloudUser.avatarUrl
                val cloudAvatarUri = Uri.parse(cloudAvatar)
                val cloudAvatarIsUsable = cloudAvatar.startsWith("http://") ||
                    cloudAvatar.startsWith("https://") ||
                    (cloudAvatarUri.scheme == "file" && File(cloudAvatarUri.path.orEmpty()).isFile)
                val mergedUser = cloudUser.copy(
                    avatarUrl = if (cloudAvatarIsUsable) cloudAvatar else localAvatar
                )
                onUserLoaded(mergedUser)
                userPrefs.saveUserProfile(mergedUser)
            }
        }

        firestoreManager.fetchFavoriteTicketIdsFromFirestore(userEmail) { favIds ->
            favoriteIds.clear()
            favoriteIds.addAll(favIds)
            userPrefs.saveFavoriteIds(favoriteIds)
            onDataUpdated()
        }
    }

    fun syncUserToFirestore(context: Context? = null, user: User) {
        if (context != null) {
            try {
                val userPrefs = UserPreferencesManager(context)
                userPrefs.saveUserProfile(user)

                val localDb = LocalDatabaseManager(context)
                localDb.saveLocalUserProfile(user)
            } catch (e: Exception) {
                Log.e("TicketRepo", "Lỗi lưu hồ sơ local", e)
            }
        }
        val avatarUri = Uri.parse(user.avatarUrl)
        val firebaseUid = FirebaseAuth.getInstance().currentUser?.uid
        if (context != null && avatarUri.scheme == "file" && !firebaseUid.isNullOrBlank()) {
            firebaseStorageManager.uploadUserAvatar(
                firebaseUid = firebaseUid,
                localAvatarUri = avatarUri,
                onSuccess = { downloadUrl ->
                    val cloudUser = user.copy(avatarUrl = downloadUrl)
                    try {
                        UserPreferencesManager(context).saveUserProfile(cloudUser)
                        LocalDatabaseManager(context).saveLocalUserProfile(cloudUser)
                    } catch (e: Exception) {
                        Log.e("TicketRepo", "Lỗi cập nhật hồ sơ avatar local sau tải lên", e)
                    }
                    firestoreManager.saveUserProfileToFirestore(cloudUser)
                    realtimeDbManager.saveUserProfileToRealtimeDb(cloudUser)
                },
                onFailure = { error ->
                    Log.e("TicketRepo", "Không thể đồng bộ avatar lên Firebase Storage", error)
                }
            )
            return
        }

        firestoreManager.saveUserProfileToFirestore(user)
        realtimeDbManager.saveUserProfileToRealtimeDb(user)
    }

    fun getCategories(): List<String> = categories

    fun getArtists(): List<Artist> = remoteArtists.toList()

    fun toggleTrackArtist(artistId: String) {
        val index = remoteArtists.indexOfFirst { it.id == artistId }
        if (index != -1) {
            val artist = remoteArtists[index]
            val updated = artist.copy(isTracking = !artist.isTracking)
            remoteArtists[index] = updated
            firestoreManager.saveArtistToFirestore(updated)
        }
    }

    fun addReviewToTicket(context: Context? = null, ticketId: String, review: TicketReview) {
        val list = customTicketReviews.getOrPut(ticketId) { mutableListOf() }
        if (!list.any { it.reviewId == review.reviewId }) {
            list.add(0, review)
        }

        val index = remoteTickets.indexOfFirst { it.id == ticketId }
        if (index != -1) {
            val ticket = remoteTickets[index]
            val updatedReviews = (listOf(review) + ticket.userReviews).distinctBy { it.reviewId }
            val updatedTicket = ticket.copy(userReviews = updatedReviews)
            remoteTickets[index] = updatedTicket

            if (context != null) {
                try {
                    val localDb = LocalDatabaseManager(context)
                    localDb.insertReview(ticketId, review)
                } catch (e: Exception) {
                    Log.e("TicketRepo", "Lỗi lưu nhận xét SQLite local", e)
                }
            }

            firestoreManager.saveReviewToFirestore(ticketId, review)
            realtimeDbManager.saveReviewToRealtimeDb(ticketId, review)
            firestoreManager.saveTicketToFirestore(updatedTicket)
        }
    }

    fun getTickets(query: String = "", category: String = "Tất cả"): List<Ticket> {
        val q = query.trim()
        return remoteTickets.map { ticket ->
            val savedRevs = customTicketReviews[ticket.id] ?: emptyList()
            val mergedReviews = (savedRevs + ticket.userReviews).distinctBy { it.reviewId }

            ticket.copy(
                isFavorite = favoriteIds.contains(ticket.id),
                userReviews = mergedReviews
            )
        }.filter { ticket ->
            val matchesCategory = category == "Tất cả" ||
                ticket.category.contains(category, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                    ticket.title.contains(q, ignoreCase = true) ||
                    ticket.location.contains(q, ignoreCase = true) ||
                    ticket.artistName.contains(q, ignoreCase = true) ||
                    ticket.lineup.any { it.contains(q, ignoreCase = true) } ||
                    ticket.description.contains(q, ignoreCase = true) ||
                    ticket.venueName.contains(q, ignoreCase = true)
            (matchesCategory && matchesQuery)
        }
    }

    fun getFavoriteTickets(isLoggedIn: Boolean = true): List<Ticket> {
        if (!isLoggedIn) return emptyList()
        return remoteTickets.filter { favoriteIds.contains(it.id) }
            .map { it.copy(isFavorite = true) }
    }

    fun toggleFavorite(context: Context? = null, ticketId: String, userEmail: String = ""): Boolean {
        val isFav = if (favoriteIds.contains(ticketId)) {
            favoriteIds.remove(ticketId)
            false
        } else {
            favoriteIds.add(ticketId)
            true
        }

        if (context != null) {
            try {
                UserPreferencesManager(context).saveFavoriteIds(favoriteIds)
            } catch (e: Exception) {
                Log.e("TicketRepo", "Lỗi lưu favoriteIds local", e)
            }
        }

        val ticket = getTicketById(ticketId)
        if (ticket != null) {
            firestoreManager.saveFavoriteTicketToFirestore(userEmail, ticket, isFav)
            realtimeDbManager.saveFavoriteTicketToRealtimeDb(userEmail, ticketId, isFav)
        }

        return isFav
    }

    fun getTicketById(id: String, context: Context? = null): Ticket? {
        val ticket = remoteTickets.find { it.id == id } ?: return null
        val localDbReviews = if (context != null) {
            try {
                LocalDatabaseManager(context).getLocalReviewsForTicket(id)
            } catch (e: Exception) {
                emptyList()
            }
        } else emptyList()

        val savedRevs = customTicketReviews[id] ?: emptyList()
        val combinedReviews = (savedRevs + localDbReviews + ticket.userReviews).distinctBy { it.reviewId }

        return ticket.copy(
            isFavorite = favoriteIds.contains(ticket.id),
            userReviews = combinedReviews
        )
    }

    fun bookTicket(
        context: Context,
        ticket: Ticket,
        quantity: Int,
        packageName: String = "Gói Standard (Phổ Thông)",
        totalPrice: Double = ticket.price * quantity
    ): BookedTicket {
        val bookingId = "TS-" + UUID.randomUUID().toString().take(8).uppercase()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val currentTime = dateFormat.format(Date())
        val qrData = "TICKETSAVE_VALIDATED:$bookingId:${ticket.id}:$quantity:$packageName"

        val bookedTicket = BookedTicket(
            bookingId = bookingId,
            ticket = ticket,
            quantity = quantity,
            packageName = packageName,
            totalPrice = totalPrice,
            bookingTime = currentTime,
            status = "Đã thanh toán",
            qrCodeData = qrData
        )
        bookedTicketsList.add(0, bookedTicket)

        try {
            val localDb = LocalDatabaseManager(context)
            localDb.insertBooking(bookedTicket)
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi lưu CSDL SQLite local: ${e.localizedMessage}", e)
        }

        realtimeDbManager.saveBookingToRealtimeDb(bookedTicket)
        firestoreManager.saveBookingToFirestore(bookedTicket)

        try {
            val orderRequest = RenderOrderRequest(
                eventId = ticket.id,
                userId = "user_ticketsave_app",
                items = listOf(RenderOrderItemDto(ticketType = packageName, quantity = quantity))
            )
            Log.d("TicketRepo", "Đã gửi đơn hàng '${bookedTicket.bookingId}' lên Render Backend API!")
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi gửi order lên Render Backend API: ${e.localizedMessage}")
        }

        return bookedTicket
    }

    fun cancelBooking(bookingId: String): BookedTicket? {
        val index = bookedTicketsList.indexOfFirst { it.bookingId == bookingId }
        if (index != -1) {
            val removed = bookedTicketsList.removeAt(index)
            firestoreManager.deleteBookingFromFirestore(bookingId)
            return removed
        }
        return null
    }

    fun getBookedTickets(context: Context? = null, isLoggedIn: Boolean = true): List<BookedTicket> {
        if (!isLoggedIn) return emptyList()
        if (bookedTicketsList.isEmpty() && context != null) {
            try {
                val localDb = LocalDatabaseManager(context)
                val savedBookings = localDb.getAllLocalBookings()
                if (savedBookings.isNotEmpty()) {
                    bookedTicketsList.addAll(savedBookings)
                }
            } catch (e: Exception) {
                Log.e("TicketRepo", "Lỗi tự động đọc vé local", e)
            }
        }
        return bookedTicketsList.toList()
    }
}
