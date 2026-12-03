package com.example.ticketsave.data.repository

import android.util.Log
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RealtimeDatabaseManager {

    private val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    private val bookingsRef: DatabaseReference by lazy { database.getReference("bookings") }
    private val favoritesRef: DatabaseReference by lazy { database.getReference("favorites") }
    private val reviewsRef: DatabaseReference by lazy { database.getReference("reviews") }
    private val usersRef: DatabaseReference by lazy { database.getReference("users") }
    private val announcementsRef: DatabaseReference by lazy { database.getReference("announcements") }

    init {
        // Ghi thông điệp chào mừng khởi tạo lên Firebase Realtime Database
        val welcomeRef = database.getReference("message")
        welcomeRef.setValue("Hello, TicketSave Realtime Sync!")
    }

    fun saveBookingToRealtimeDb(bookedTicket: BookedTicket) {
        try {
            val bookingMap = mapOf(
                "bookingId" to bookedTicket.bookingId,
                "ticketId" to bookedTicket.ticket.id,
                "ticketTitle" to bookedTicket.ticket.title,
                "quantity" to bookedTicket.quantity,
                "packageName" to bookedTicket.packageName,
                "totalPrice" to bookedTicket.totalPrice,
                "bookingTime" to bookedTicket.bookingTime,
                "status" to bookedTicket.status,
                "qrCodeData" to bookedTicket.qrCodeData
            )
            bookingsRef.child(bookedTicket.bookingId).setValue(bookingMap)
                .addOnSuccessListener {
                    Log.d("RealtimeDB", "Đã lưu đơn vé ${bookedTicket.bookingId} lên Firebase Realtime Database!")
                }
                .addOnFailureListener { e ->
                    Log.e("RealtimeDB", "Lỗi ghi đơn vé lên Realtime DB: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("RealtimeDB", "Lỗi Realtime DB Exception: ${e.localizedMessage}", e)
        }
    }

    fun deleteBookingFromRealtimeDb(bookingId: String) {
        bookingsRef.child(bookingId).removeValue()
            .addOnFailureListener { e ->
                Log.e("RealtimeDB", "Lỗi xóa đơn vé Realtime DB: ${e.localizedMessage}", e)
            }
    }

    fun saveUserProfileToRealtimeDb(user: User) {
        if (user.email.isBlank()) return
        try {
            val userDocId = user.email.replace(".", "_")
            val userMap = mapOf(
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
            usersRef.child(userDocId).setValue(userMap)
                .addOnSuccessListener {
                    Log.d("RealtimeDB", "Đã lưu hồ sơ cá nhân '${user.name}' lên Firebase Realtime Database!")
                }
                .addOnFailureListener { e ->
                    Log.e("RealtimeDB", "Lỗi ghi hồ sơ người dùng lên Realtime DB: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("RealtimeDB", "Lỗi Realtime DB Exception: ${e.localizedMessage}", e)
        }
    }

    fun saveFavoriteTicketToRealtimeDb(userEmail: String, ticketId: String, isFavorite: Boolean) {
        val userDocId = if (userEmail.isNotBlank()) userEmail.replace(".", "_") else "guest_user"
        try {
            val favRef = favoritesRef.child(userDocId).child(ticketId)
            if (isFavorite) {
                favRef.setValue(true)
                    .addOnSuccessListener {
                        Log.d("RealtimeDB", "Đã lưu vé yêu thích $ticketId lên Realtime DB!")
                    }
            } else {
                favRef.removeValue()
            }
        } catch (e: Exception) {
            Log.e("RealtimeDB", "Lỗi Realtime DB Favorite: ${e.localizedMessage}", e)
        }
    }

    fun saveReviewToRealtimeDb(ticketId: String, review: TicketReview) {
        try {
            val reviewMap = mapOf(
                "reviewId" to review.reviewId,
                "ticketId" to ticketId,
                "userName" to review.userName,
                "userAvatar" to review.userAvatar,
                "rating" to review.rating,
                "date" to review.date,
                "comment" to review.comment
            )
            reviewsRef.child(ticketId).child(review.reviewId).setValue(reviewMap)
                .addOnSuccessListener {
                    Log.d("RealtimeDB", "Đã lưu đánh giá ${review.reviewId} lên Realtime DB!")
                }
                .addOnFailureListener { e ->
                    Log.e("RealtimeDB", "Lỗi lưu đánh giá Realtime DB: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("RealtimeDB", "Lỗi Realtime DB Exception: ${e.localizedMessage}", e)
        }
    }

    fun listenForRealtimeAnnouncements(onAnnouncementReceived: (String) -> Unit) {
        announcementsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val value = snapshot.getValue(String::class.java)
                if (!value.isNullOrBlank()) {
                    Log.d("RealtimeDB", "Nhận thông báo Realtime từ Firebase: $value")
                    onAnnouncementReceived(value)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("RealtimeDB", "Lỗi đọc dữ liệu Realtime DB: ${error.message}", error.toException())
            }
        })
    }
}
