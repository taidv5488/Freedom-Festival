package com.example.ticketsave.data.repository

import android.content.Context
import android.util.Log
import com.example.ticketsave.data.api.ApiFootballClient
import com.example.ticketsave.data.api.PublicOpenApiClient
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

    private var remoteTickets = mutableListOf<Ticket>()
    private var remoteArtists = mutableListOf<Artist>()
    private val bookedTicketsList = mutableListOf<BookedTicket>()
    private val realtimeDbManager = RealtimeDatabaseManager()
    private val firestoreManager = FirebaseFirestoreManager()

    suspend fun fetchTicketsFromApi(query: String = "", category: String = "Tất cả"): List<Ticket> = withContext(Dispatchers.IO) {
        val fetchedList = mutableListOf<Ticket>()

        // 1. Kết nối OpenFootball Public REST API (100% Miễn phí, Không cần API Key)
        try {
            val openFbResponse = PublicOpenApiClient.api.getOpenFootballMatches()
            val matches = openFbResponse.matches?.take(10) ?: emptyList()
            val openFbTickets = matches.mapIndexed { idx, match -> match.toTicketModel(idx + 1) }
            if (openFbTickets.isNotEmpty()) {
                fetchedList.addAll(openFbTickets)
                Log.d("TicketRepo", "OpenFootball Public API trả về thành công ${openFbTickets.size} trận đấu live")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi mạng / HTTP khi gọi OpenFootball Public API", e)
        }

        // 2. Kết nối API-Football (v3.football.api-sports.io - V.League 1 mùa 2024)
        try {
            val fbResponse = ApiFootballClient.api.getFixtures(leagueId = 340, season = 2024)
            val fbTickets = fbResponse.response?.map { it.toDomainModel() } ?: emptyList()
            if (fbTickets.isNotEmpty()) {
                fetchedList.addAll(fbTickets)
                Log.d("TicketRepo", "API-Football trả về thành công ${fbTickets.size} trận đấu V-League")
            } else {
                Log.w("TicketRepo", "API-Football trả về response: [] (Kiểm tra x-apisports-key trên https://dashboard.api-football.com)")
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

        // Chỉ lưu và hiển thị những gì mạng API trả về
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

    // Nạp toàn bộ hồ sơ người dùng, vé đã mua từ SQLite local và nạp vé yêu thích từ Firebase Cloud với Callback tức thì
    fun loadSavedUserDataFromFirebaseAndLocal(
        context: Context,
        userEmail: String = "",
        onUserLoaded: (User) -> Unit = {},
        onDataUpdated: () -> Unit = {}
    ) {
        // Nạp Hồ sơ người dùng từ SQLite Local
        try {
            val localDb = LocalDatabaseManager(context)
            val savedUser = localDb.getLocalUserProfile()
            if (savedUser != null && savedUser.isLoggedIn) {
                onUserLoaded(savedUser)
                Log.d("TicketRepo", "Đã nạp hồ sơ người dùng từ SQLite Local: ${savedUser.name}")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi nạp hồ sơ local", e)
        }

        // Nạp Hồ sơ người dùng từ Firebase Cloud Firestore
        firestoreManager.fetchUserProfileFromFirestore(userEmail) { cloudUser ->
            if (cloudUser != null) {
                onUserLoaded(cloudUser)
                try {
                    val localDb = LocalDatabaseManager(context)
                    localDb.saveLocalUserProfile(cloudUser)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // Nạp Vé đã mua từ SQLite Local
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

        // Nạp Vé Yêu thích từ Firebase Cloud Firestore
        firestoreManager.fetchFavoriteTicketIdsFromFirestore(userEmail) { favIds ->
            if (favIds.isNotEmpty()) {
                favoriteIds.addAll(favIds)
                Log.d("TicketRepo", "Đã nạp ${favIds.size} vé yêu thích từ Firebase Cloud!")
            }
            onDataUpdated()
        }
    }

    fun syncUserToFirestore(context: Context? = null, user: User) {
        if (context != null) {
            try {
                val localDb = LocalDatabaseManager(context)
                localDb.saveLocalUserProfile(user)
            } catch (e: Exception) {
                Log.e("TicketRepo", "Lỗi lưu hồ sơ local", e)
            }
        }
        firestoreManager.saveUserProfileToFirestore(user)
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

    fun addReviewToTicket(ticketId: String, review: TicketReview) {
        val index = remoteTickets.indexOfFirst { it.id == ticketId }
        if (index != -1) {
            val ticket = remoteTickets[index]
            val updatedReviews = listOf(review) + ticket.userReviews
            val updatedTicket = ticket.copy(userReviews = updatedReviews)
            remoteTickets[index] = updatedTicket

            // Đồng bộ đánh giá lên CSDL Firestore Cloud & Realtime DB
            firestoreManager.saveReviewToFirestore(ticketId, review)
            realtimeDbManager.saveReviewToRealtimeDb(ticketId, review)
            firestoreManager.saveTicketToFirestore(updatedTicket)
        }
    }

    fun getTickets(query: String = "", category: String = "Tất cả"): List<Ticket> {
        val q = query.trim()
        return remoteTickets.map { ticket ->
            ticket.copy(isFavorite = favoriteIds.contains(ticket.id))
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

    fun toggleFavorite(ticketId: String, userEmail: String = ""): Boolean {
        val isFav = if (favoriteIds.contains(ticketId)) {
            favoriteIds.remove(ticketId)
            false
        } else {
            favoriteIds.add(ticketId)
            true
        }

        val ticket = getTicketById(ticketId)
        if (ticket != null) {
            // Đồng bộ vé yêu thích lên Firebase Cloud Firestore & Realtime DB
            firestoreManager.saveFavoriteTicketToFirestore(userEmail, ticket, isFav)
            realtimeDbManager.saveFavoriteTicketToRealtimeDb(userEmail, ticketId, isFav)
        }

        return isFav
    }

    fun getTicketById(id: String): Ticket? {
        val ticket = remoteTickets.find { it.id == id } ?: return null
        return ticket.copy(isFavorite = favoriteIds.contains(ticket.id))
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

        // 1. Lưu CSDL Nội Địa SQLite Local (Không bao giờ mất ngay cả khi thoát app)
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
