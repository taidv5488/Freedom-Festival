package com.example.ticketsave.data.repository

import android.util.Log
import com.example.ticketsave.data.api.ApiFootballClient
import com.example.ticketsave.data.api.PublicOpenApiClient
import com.example.ticketsave.data.api.TicketApiClient
import com.example.ticketsave.data.db.FirebaseFirestoreManager
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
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

        // 4. Kết nối Local Mock API (EventApi - btT4)
        try {
            val localCat = when (category.trim().lowercase(Locale.ROOT)) {
                "tất cả", "bóng đá", "lễ hội", "hài kịch", "triển lãm" -> null
                "ca sĩ", "concert" -> "Âm nhạc"
                "du lịch" -> "Du lịch"
                "rạp phim" -> "Rạp phim"
                "thể thao" -> "Thể thao"
                else -> category
            }
            val demoEvents = com.example.ticketsave.data.api.EventApi.getEvents(localCat)
            val demoTickets = demoEvents.map { demo ->
                Ticket(
                    id = "demo_${demo.id}",
                    title = demo.title,
                    category = demo.category,
                    location = demo.location,
                    date = demo.date,
                    time = demo.time,
                    price = demo.price.toDouble(),
                    originalPrice = demo.price * 1.2,
                    imageUrl = demo.imageUrl,
                    description = demo.description,
                    venueName = demo.venueName,
                    venueCity = demo.city
                )
            }
            if (demoTickets.isNotEmpty()) {
                fetchedList.addAll(0, demoTickets)
                Log.d("TicketRepo", "Local Mock API (btT4) trả về thành công ${demoTickets.size} sự kiện")
            }
        } catch (e: Exception) {
            Log.e("TicketRepo", "Lỗi khi gọi Local Mock API (btT4)", e)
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

    fun syncUserToFirestore(user: User) {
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

    fun getTickets(query: String = "", category: String = "Tất cả"): List<Ticket> {
        val q = query.trim()
        return remoteTickets.map { ticket ->
            ticket.copy(isFavorite = favoriteIds.contains(ticket.id))
        }.filter { ticket ->
            val matchesCategory = matchesCategory(ticket.category, category)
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

    private fun matchesCategory(ticketCategory: String, selectedCategory: String): Boolean {
        if (selectedCategory.equals("Tất cả", ignoreCase = true)) return true

        val ticketCategoryLower = ticketCategory.lowercase(Locale.ROOT)
        return when (selectedCategory.trim().lowercase(Locale.ROOT)) {
            "ca sĩ", "concert" -> ticketCategoryLower.contains("ca sĩ") ||
                    ticketCategoryLower.contains("âm nhạc") ||
                    ticketCategoryLower.contains("concert")
            "du lịch" -> ticketCategoryLower.contains("du lịch")
            "rạp phim" -> ticketCategoryLower.contains("rạp phim")
            "thể thao" -> ticketCategoryLower.contains("thể thao")
            else -> ticketCategoryLower.contains(selectedCategory.trim().lowercase(Locale.ROOT))
        }
    }

    fun getFavoriteTickets(): List<Ticket> {
        return remoteTickets.filter { favoriteIds.contains(it.id) }
            .map { it.copy(isFavorite = true) }
    }

    fun toggleFavorite(ticketId: String): Boolean {
        val isFav = if (favoriteIds.contains(ticketId)) {
            favoriteIds.remove(ticketId)
            false
        } else {
            favoriteIds.add(ticketId)
            true
        }
        return isFav
    }

    fun getTicketById(id: String): Ticket? {
        val ticket = remoteTickets.find { it.id == id } ?: return null
        return ticket.copy(isFavorite = favoriteIds.contains(ticket.id))
    }

    fun bookTicket(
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

        // 1. Đồng bộ dữ liệu đơn vé đặt trực tiếp lên CSDL Firebase Realtime Database
        realtimeDbManager.saveBookingToRealtimeDb(bookedTicket)

        // 2. Đồng bộ dữ liệu đơn vé đặt trực tiếp lên CSDL Firebase Cloud Firestore
        firestoreManager.saveBookingToFirestore(bookedTicket)

        return bookedTicket
    }

    fun getBookedTickets(): List<BookedTicket> = bookedTicketsList.toList()
}
