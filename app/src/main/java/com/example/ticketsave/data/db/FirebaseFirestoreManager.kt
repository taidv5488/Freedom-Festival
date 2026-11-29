package com.example.ticketsave.data.db

import android.util.Log
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class FirebaseFirestoreManager {

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    companion object {
        private const val COLLECTION_TICKETS = "tickets"
        private const val COLLECTION_BOOKINGS = "booked_tickets"
        private const val COLLECTION_USERS = "users"
    }

    // Ghi vé sự kiện lên Firebase Cloud Firestore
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
                "organizer" to ticket.organizer
            )
            firestore.collection(COLLECTION_TICKETS)
                .document(ticket.id)
                .set(ticketData)
                .addOnSuccessListener {
                    Log.d("Firestore", "Đã lưu vé '${ticket.title}' lên CSDL Firebase Firestore Cloud!")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Lỗi ghi Firestore: ${e.localizedMessage}", e)
                }
        } catch (e: Exception) {
            Log.e("Firestore", "Lỗi Firestore Exception: ${e.localizedMessage}", e)
        }
    }

    // Ghi đơn vé đã đặt lên Firebase Cloud Firestore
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
                "qrCodeData" to bookedTicket.qrCodeData
            )
            firestore.collection(COLLECTION_BOOKINGS)
                .document(bookedTicket.bookingId)
                .set(bookingData)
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

    // Lắng nghe dữ liệu đơn vé cập nhật thời gian thực từ Firebase Cloud Firestore
    fun listenRealtimeBookingsFromFirestore(onBookingsUpdated: (List<Map<String, Any>>) -> Unit) {
        firestore.collection(COLLECTION_BOOKINGS)
            .orderBy("bookingTime", Query.Direction.DESCENDING)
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
