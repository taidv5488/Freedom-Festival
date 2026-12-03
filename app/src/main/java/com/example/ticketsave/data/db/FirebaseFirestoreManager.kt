package com.example.ticketsave.data.db

import android.util.Log
import com.example.ticketsave.data.model.Artist
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

class FirebaseFirestoreManager {

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    companion object {
        private const val COLLECTION_TICKETS = "tickets"
        private const val COLLECTION_ARTISTS = "artists"
        private const val COLLECTION_BOOKINGS = "booked_tickets"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_REVIEWS = "reviews"
    }

    fun saveTicketToFirestore(ticket: Ticket) {
        try {
            val ticketData = mapOf(
                "id" to ticket.id,
                "title" to ticket.title,
                "category" to ticket.category,
                "location" to ticket.location,
                "date" to ticket.date,
                "time" to ticket.time,
                "price" to ticket.price,
                "originalPrice" to ticket.originalPrice,
                "rating" to ticket.rating,
                "soldCount" to ticket.soldCount,
                "description" to ticket.description,
                "organizer" to ticket.organizer,
                "artistName" to ticket.artistName,
                "venueName" to ticket.venueName,
                "venueCity" to ticket.venueCity,
                "ticketStatus" to ticket.ticketStatus,
                "ticketUrl" to ticket.ticketUrl,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection(COLLECTION_TICKETS)
                .document(ticket.id)
                .set(ticketData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d("Firestore", "Đã đồng bộ vé '${ticket.title}' lên Firestore Cloud!")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi ghi vé Firestore: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi Firestore Exception: ${e.localizedMessage}", e)
        }
    }

    fun saveArtistToFirestore(artist: Artist) {
        try {
            val artistData = mapOf(
                "id" to artist.id,
                "name" to artist.name,
                "avatarEmoji" to artist.avatarEmoji,
                "genre" to artist.genre,
                "trackerCount" to artist.trackerCount,
                "upcomingEventsCount" to artist.upcomingEventsCount,
                "isTracking" to artist.isTracking,
                "artistUrl" to artist.artistUrl,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection(COLLECTION_ARTISTS)
                .document(artist.id)
                .set(artistData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d("Firestore", "Đã đồng bộ nghệ sĩ '${artist.name}' lên Firestore Cloud!")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi ghi nghệ sĩ Firestore: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi Firestore Exception: ${e.localizedMessage}", e)
        }
    }

    fun saveUserProfileToFirestore(user: User) {
        if (!user.isLoggedIn || user.email.isBlank()) return
        try {
            val docId = user.email.replace(".", "_")
            val userData = mapOf(
                "name" to user.name,
                "email" to user.email,
                "phone" to user.phone,
                "address" to user.address,
                "avatarEmoji" to user.avatarEmoji,
                "avatarUrl" to user.avatarUrl,
                "memberTier" to user.memberTier,
                "isLoggedIn" to user.isLoggedIn,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore.collection(COLLECTION_USERS)
                .document(docId)
                .set(userData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d("Firestore", "Đã đồng bộ hồ sơ người dùng '${user.name}' lên Firestore Cloud!")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi ghi hồ sơ Firestore: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi Firestore Exception: ${e.localizedMessage}", e)
        }
    }

    fun fetchUserProfileFromFirestore(userEmail: String, onResult: (User?) -> Unit) {
        if (userEmail.isBlank()) {
            onResult(null)
            return
        }
        val docId = userEmail.replace(".", "_")
        try {
            firestore.collection(COLLECTION_USERS)
                .document(docId)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val name = doc.getString("name") ?: ""
                        val phone = doc.getString("phone") ?: ""
                        val address = doc.getString("address") ?: "123 Đường Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh"
                        val emoji = doc.getString("avatarEmoji") ?: "👤"
                        val url = doc.getString("avatarUrl") ?: ""
                        val tier = doc.getString("memberTier") ?: "Thành viên Mới"
                        val fetchedUser = User(
                            name = name,
                            email = userEmail,
                            phone = phone,
                            address = address,
                            avatarEmoji = emoji,
                            avatarUrl = url,
                            memberTier = tier,
                            isLoggedIn = true
                        )
                        Log.d("Firestore", "Đã nạp hồ sơ người dùng '$name' từ Firebase Cloud!")
                        onResult(fetchedUser)
                    } else {
                        onResult(null)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi đọc hồ sơ từ Firestore: ${e.localizedMessage}", e)
                    onResult(null)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Exception đọc hồ sơ Firestore: ${e.localizedMessage}", e)
            onResult(null)
        }
    }

    fun saveBookingToFirestore(bookedTicket: BookedTicket) {
        try {
            val bookingData = mapOf(
                "bookingId" to bookedTicket.bookingId,
                "ticketId" to bookedTicket.ticket.id,
                "ticketTitle" to bookedTicket.ticket.title,
                "quantity" to bookedTicket.quantity,
                "packageName" to bookedTicket.packageName,
                "totalPrice" to bookedTicket.totalPrice,
                "bookingTime" to bookedTicket.bookingTime,
                "status" to bookedTicket.status,
                "qrCodeData" to bookedTicket.qrCodeData,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection(COLLECTION_BOOKINGS)
                .document(bookedTicket.bookingId)
                .set(bookingData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d("Firestore", "Đã lưu đơn vé '${bookedTicket.bookingId}' lên CSDL Firebase Firestore Cloud!")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi lưu đơn vé Firestore: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi Firestore Exception: ${e.localizedMessage}", e)
        }
    }

    fun deleteBookingFromFirestore(bookingId: String) {
        firestore.collection(COLLECTION_BOOKINGS)
            .document(bookingId)
            .delete()
            .addOnFailureListener { e ->
                Log.e("Firestore", "Lỗi xóa đơn vé Firestore: ${e.localizedMessage}", e)
            }
    }

    fun saveReviewToFirestore(ticketId: String, review: TicketReview) {
        try {
            val reviewData = mapOf(
                "reviewId" to review.reviewId,
                "ticketId" to ticketId,
                "userName" to review.userName,
                "userAvatar" to review.userAvatar,
                "rating" to review.rating,
                "date" to review.date,
                "comment" to review.comment,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection(COLLECTION_REVIEWS)
                .document(review.reviewId)
                .set(reviewData, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d("Firestore", "Đã lưu đánh giá '${review.reviewId}' lên CSDL Firebase Firestore Cloud!")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi lưu đánh giá Firestore: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi Firestore Exception: ${e.localizedMessage}", e)
        }
    }

    fun fetchAllReviewsFromFirestore(onReviewsFetched: (Map<String, List<TicketReview>>) -> Unit) {
        try {
            firestore.collection(COLLECTION_REVIEWS)
                .get()
                .addOnSuccessListener { snapshot ->
                    val map = mutableMapOf<String, MutableList<TicketReview>>()
                    for (doc in snapshot.documents) {
                        val ticketId = doc.getString("ticketId") ?: continue
                        val reviewId = doc.getString("reviewId") ?: doc.id
                        val userName = doc.getString("userName") ?: "Khán giả TicketSave"
                        val userAvatar = doc.getString("userAvatar") ?: "👤"
                        val rating = doc.getDouble("rating") ?: 5.0
                        val date = doc.getString("date") ?: "Hôm nay"
                        val comment = doc.getString("comment") ?: continue

                        val review = TicketReview(
                            reviewId = reviewId,
                            userName = userName,
                            userAvatar = userAvatar,
                            rating = rating,
                            date = date,
                            comment = comment
                        )
                        map.getOrPut(ticketId) { mutableListOf() }.add(review)
                    }
                    Log.d("Firestore", "Đã nạp thành công ${snapshot.size()} nhận xét đánh giá từ Firebase Cloud!")
                    onReviewsFetched(map)
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi nạp reviews Firestore: ${e.localizedMessage}", e)
                    onReviewsFetched(emptyMap())
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Exception nạp reviews Firestore: ${e.localizedMessage}", e)
            onReviewsFetched(emptyMap())
        }
    }

    // Cấu trúc CSDL Firestore: Đồng bộ Vé Yêu Thích (favorites)
    fun saveFavoriteTicketToFirestore(userEmail: String, ticket: Ticket, isFavorite: Boolean) {
        val userDocId = if (userEmail.isNotBlank()) userEmail.replace(".", "_") else "guest_user"
        try {
            val favRef = firestore.collection(COLLECTION_USERS)
                .document(userDocId)
                .collection("favorites")
                .document(ticket.id)

            if (isFavorite) {
                val favData = mapOf(
                    "ticketId" to ticket.id,
                    "title" to ticket.title,
                    "category" to ticket.category,
                    "price" to ticket.price,
                    "location" to ticket.location,
                    "savedAt" to System.currentTimeMillis()
                )
                favRef.set(favData, SetOptions.merge())
                    .addOnSuccessListener {
                        Log.d("Firestore", "Đã đồng bộ vé yêu thích '${ticket.title}' lên Firebase Firestore Cloud!")
                    }
            } else {
                favRef.delete()
                    .addOnSuccessListener {
                        Log.d("Firestore", "Đã xóa vé yêu thích '${ticket.title}' khỏi Firebase Firestore Cloud!")
                    }
            }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi lưu vé yêu thích Firestore: ${e.localizedMessage}", e)
        }
    }

    // Nạp danh sách ID các vé đã thả Yêu Thích từ Firebase Cloud Firestore
    fun fetchFavoriteTicketIdsFromFirestore(userEmail: String, onResult: (Set<String>) -> Unit) {
        val userDocId = if (userEmail.isNotBlank()) userEmail.replace(".", "_") else "guest_user"
        try {
            firestore.collection(COLLECTION_USERS)
                .document(userDocId)
                .collection("favorites")
                .get()
                .addOnSuccessListener { snapshot ->
                    val ids = snapshot.documents.map { it.id }.toSet()
                    Log.d("Firestore", "Đã nạp thành công ${ids.size} vé yêu thích từ Firebase Cloud cho '$userEmail'!")
                    onResult(ids)
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi đọc vé yêu thích từ Firestore: ${e.localizedMessage}", e)
                    onResult(emptySet())
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Exception đọc vé yêu thích Firestore: ${e.localizedMessage}", e)
            onResult(emptySet())
        }
    }

    fun seedDatasetToFirestore(tickets: List<Ticket>, artists: List<Artist>, user: User) {
        tickets.forEach { saveTicketToFirestore(it) }
        artists.forEach { saveArtistToFirestore(it) }
        saveUserProfileToFirestore(user)
    }

    fun listenRealtimeBookingsFromFirestore(onBookingsUpdated: (List<Map<String, Any>>) -> Unit) {
        firestore.collection(COLLECTION_BOOKINGS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firestore", "Lỗi lắng nghe Firestore Realtime: ${error.localizedMessage}", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.data }
                    Log.d("Firestore", "Nhận được ${list.size} đơn vé trực tiếp từ Firestore Cloud!")
                    onBookingsUpdated(list)
                }
            }
    }
}
