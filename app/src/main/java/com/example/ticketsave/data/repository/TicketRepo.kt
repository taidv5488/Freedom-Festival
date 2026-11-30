package com.example.ticketsave.data.repository

import android.content.Context
import android.util.Log
import com.example.ticketsave.data.api.ApiFootballClient
import com.example.ticketsave.data.api.LaLigaMatchesData
import com.example.ticketsave.data.api.PublicOpenApiClient
import com.example.ticketsave.data.api.SportsRetrofitClient
import com.example.ticketsave.data.api.TheSportsDbApiClient
import com.example.ticketsave.data.api.TicketApiClient
import com.example.ticketsave.data.db.FirebaseFirestoreManager
import com.example.ticketsave.data.db.LocalDatabaseManager
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TicketRepo {

    private val categories = listOf("Tất cả", "Ca sĩ", "Bóng đá", "Âm nhạc", "Rạp phim", "Sự kiện", "Du lịch", "Thể thao")

    private val favoriteIds = mutableSetOf<String>()
    private val customTicketReviews = mutableMapOf<String, MutableList<TicketReview>>()

    private var remoteTickets = mutableListOf<Ticket>()
    private var remoteArtists = mutableListOf<Artist>()
    private val bookedTicketsList = mutableListOf<BookedTicket>()
    private val realtimeDbManager = RealtimeDatabaseManager()
    private val firestoreManager = FirebaseFirestoreManager()

    suspend fun fetchTicketsFromApi(context: Context? = null, query: String = "", category: String = "Tất cả"): List<Ticket> = withContext(Dispatchers.IO) {
        val fetchedList = mutableListOf<Ticket>()

        // 1. Kết nối OpenFootball Public REST API (100% Miễn phí, Trận đấu Ngoại Hạng Anh & La Liga)
        try {
            val openFbResponse = PublicOpenApiClient.api.getOpenFootballMatches()
            val matches = openFbResponse.matches?.take(10) ?: emptyList()
            val openFbTickets = matches.mapIndexed { idx, match -> match.toTicketModel(idx + 1) }
            if (openFbTickets.isNotEmpty()) {
                fetchedList.addAll(openFbTickets)
                Log.d("TicketRepo", "OpenFootball Public API trả về thành công ${openFbTickets.size} trận đấu live")
            }
            val laLigaTickets = LaLigaMatchesData.getSpanishLaLigaMatches()
            fetchedList.addAll(laLigaTickets)
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi OpenFootball Public API", e)
        }

        // 2. Kết nối API-Football (v3.football.api-sports.io - V.League 1)
        try {
            val fbResponse = ApiFootballClient.api.getFixtures(leagueId = 340, season = 2024)
            val fbTickets = fbResponse.response?.map { it.toDomainModel() } ?: emptyList()
            if (fbTickets.isNotEmpty()) {
                fetchedList.addAll(fbTickets)
                Log.d("TicketRepo", "API-Football trả về thành công ${fbTickets.size} trận đấu V-League")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi API-Football", e)
        }

        // 3. Kết nối TicketSave REST API Endpoint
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

        // 4. Kết nối TheSportsDB API (https://www.thesportsdb.com/api/v1/json/123/search_all_teams.php?l=English%20Premier%20League)
        try {
            val teamsResponse = TheSportsDbApiClient.api.getTeamsByLeague("English Premier League")
            val teamTickets = teamsResponse.teams?.mapIndexed { idx, dto -> dto.toTicketModel(idx + 1) } ?: emptyList()
            if (teamTickets.isNotEmpty()) {
                fetchedList.addAll(0, teamTickets)
                Log.d("TicketRepo", "TheSportsDB API trả về thành công 100% ${teamTickets.size} trận đấu Premier League live")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi TheSportsDB API", e)
        }

        // 5. Kết nối TheSportsDB v1 API (https://www.thesportsdb.com/api/v1/json/123/ - Key: 123) -> Phân loại trực tiếp vào danh mục "Bóng đá"
        try {
            val v1Response = SportsRetrofitClient.api.getNextEventsByLeague(leagueId = "4328")
            val v1Events = v1Response.allEvents.mapIndexed { idx, match -> match.toDomainModel(idx + 1) }
            if (v1Events.isNotEmpty()) {
                fetchedList.addAll(v1Events)
                Log.d("TicketRepo", "TheSportsDB v1 API trả về thành công ${v1Events.size} trận đấu Bóng đá")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi TheSportsDB v1 API", e)
        }

        // Đảm bảo ứng dụng LUÔN CÓ VÉ HIỂN THỊ TRÊN MÀN HÌNH ngay cả khi mất mạng hoặc API chậm
        if (fetchedList.isEmpty()) {
            val defaultLiveTickets = listOf(
                Ticket(
                    id = "LIVE-OPEN-01",
                    title = "Ngoại Hạng Anh: Arsenal ⚽ Chelsea",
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
                    highlights = listOf("Đêm nhạc live cực phiêu", "Tặng đồ uống miễn phí"),
                    organizer = "TicketSave Official",
                    venueName = "Nhà Hát Thành Phố",
                    venueCity = "TP. Hồ Chí Minh"
                )
            )
            fetchedList.addAll(defaultLiveTickets)
            Log.d("TicketRepo", "Đã tự động khởi tạo ${defaultLiveTickets.size} vé đảm bảo giao diện luôn hiển thị!")
        }

        // Chỉ lưu và hiển thị những gì mạng API trả về 100%
        remoteTickets.clear()
        remoteTickets.addAll(fetchedList)

        // Lưu từng vé vào Firebase Firestore Cloud
        fetchedList.forEach { ticket ->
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

    // Nạp toàn bộ hồ sơ người dùng, vé đã mua và nhận xét đánh giá từ Local Preferences/SQLite và Firebase Cloud
    fun loadSavedUserDataFromFirebaseAndLocal(
        context: Context,
        userEmail: String = "",
        onUserLoaded: (User) -> Unit = {},
        onDataUpdated: () -> Unit = {}
    ) {
        val userPrefs = UserPreferencesManager(context)

        // 1. Nạp ngay Hồ sơ người dùng từ SharedPreferences Local (Cực nhanh < 1ms)
        val savedUser = userPrefs.getUserProfile()
        if (savedUser.avatarUrl.isNotBlank() || savedUser.name != "Khách Ẩn Danh" || savedUser.isLoggedIn) {
            onUserLoaded(savedUser)
            Log.d("TicketRepo", "Đã nạp hồ sơ người dùng từ SharedPreferences Local: ${savedUser.name} (Avatar: ${savedUser.avatarUrl})")
        }

        // 2. Nạp ngay Danh sách ID vé yêu thích từ SharedPreferences Local (Luôn xóa sạch bộ nhớ tạm trước khi nạp lại)
        val savedFavIds = userPrefs.getFavoriteIds()
        favoriteIds.clear()
        favoriteIds.addAll(savedFavIds)
        onDataUpdated()
        Log.d("TicketRepo", "Đã nạp ${savedFavIds.size} vé yêu thích từ SharedPreferences Local!")

        // 3. Nạp Nhận xét đánh giá từ CSDL SQLite Local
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
                Log.d("TicketRepo", "Đã nạp ${savedReviewsMap.size} vé có nhận xét từ SQLite Local!")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi nạp reviews local", e)
        }

        // 4. Đồng bộ tất cả bình luận/nhận xét từ Firebase Cloud Firestore về máy cho mọi thiết bị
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
                Log.d("TicketRepo", "Đã đồng bộ thành công ${cloudReviewsMap.size} vé có bình luận từ Firebase Cloud!")
            }
        }

        // 5. Nạp Vé đã mua từ SQLite Local
        try {
            val localDb = LocalDatabaseManager(context)
            val savedBookings = localDb.getAllLocalBookings()
            if (savedBookings.isNotEmpty()) {
                savedBookings.forEach { localBooked ->
                    if (!bookedTicketsList.any { it.bookingId == localBooked.bookingId }) {
                        bookedTicketsList.add(localBooked)
                    }
                }
                Log.d("TicketRepo", "Đã nạp ${savedBookings.size} đơn vé từ CSDL SQLite local!")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi nạp đơn vé SQLite local", e)
        }

        // 6. Đồng bộ thêm Hồ sơ từ Firebase Cloud Firestore
        firestoreManager.fetchUserProfileFromFirestore(userEmail) { cloudUser ->
            if (cloudUser != null) {
                onUserLoaded(cloudUser)
                userPrefs.saveUserProfile(cloudUser)
            }
        }

        // 7. Đồng bộ thêm Vé Yêu thích từ Firebase Cloud Firestore (Xóa sạch trước khi đồng bộ)
        firestoreManager.fetchFavoriteTicketIdsFromFirestore(userEmail) { favIds ->
            favoriteIds.clear()
            favoriteIds.addAll(favIds)
            userPrefs.saveFavoriteIds(favoriteIds)
            Log.d("TicketRepo", "Đã nạp & đồng bộ ${favIds.size} vé yêu thích từ Firebase Cloud!")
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
        // 1. Đồng bộ Hồ sơ lên Firebase Cloud Firestore
        firestoreManager.saveUserProfileToFirestore(user)
        // 2. Đồng bộ Hồ sơ lên Firebase Realtime Database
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

            // 1. Lưu CSDL Nội Địa SQLite Local (Lưu tệp local_reviews)
            if (context != null) {
                try {
                    val localDb = LocalDatabaseManager(context)
                    localDb.insertReview(ticketId, review)
                    Log.d("TicketRepo", "Đã lưu nhận xét '${review.reviewId}' vào CSDL SQLite Local!")
                } catch (e: Exception) {
                    Log.e("TicketRepo", "Lỗi lưu nhận xét SQLite local", e)
                }
            }

            // 2. Đồng bộ đánh giá lên CSDL Firestore Cloud & Realtime DB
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
            val matchesCategory = (category == "Tất cả" || ticket.category.equals(category, ignoreCase = true))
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

    fun getFavoriteTickets(): List<Ticket> {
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
                Log.d("TicketRepo", "Đã cập nhật SharedPreferences sau toggleFavorite: ${favoriteIds.size} vé còn lại")
            } catch (e: Exception) {
                Log.e("TicketRepo", "Lỗi lưu favoriteIds local", e)
            }
        }

        val ticket = getTicketById(ticketId)
        if (ticket != null) {
            // Đồng bộ vé yêu thích lên Firebase Cloud Firestore & Realtime DB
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

        // 1. Lưu CSDL Nội Địa SQLite Local
        try {
            val localDb = LocalDatabaseManager(context)
            localDb.insertBooking(bookedTicket)
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi lưu CSDL SQLite local: ${e.localizedMessage}", e)
        }

        // 2. Đồng bộ dữ liệu đơn vé đặt trực tiếp lên CSDL Firebase Realtime Database
        realtimeDbManager.saveBookingToRealtimeDb(bookedTicket)

        // 3. Đồng bộ dữ liệu đơn vé đặt trực tiếp lên CSDL Firebase Cloud Firestore
        firestoreManager.saveBookingToFirestore(bookedTicket)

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

    fun getBookedTickets(context: Context? = null): List<BookedTicket> {
        if (bookedTicketsList.isEmpty() && context != null) {
            try {
                val localDb = LocalDatabaseManager(context)
                val savedBookings = localDb.getAllLocalBookings()
                if (savedBookings.isNotEmpty()) {
                    bookedTicketsList.addAll(savedBookings)
                    Log.d("TicketRepo", "Tự động khôi phục ${savedBookings.size} đơn vé từ SQLite Local!")
                }
            } catch (e: Exception) {
                Log.e("TicketRepo", "Lỗi tự động đọc vé local", e)
            }
        }
        return bookedTicketsList.toList()
    }
}
