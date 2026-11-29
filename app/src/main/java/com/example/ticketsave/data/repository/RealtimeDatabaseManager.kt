package com.example.ticketsave.data.repository

import android.util.Log
import com.example.ticketsave.data.model.BookedTicket
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RealtimeDatabaseManager {

    private val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    private val bookingsRef: DatabaseReference by lazy { database.getReference("bookings") }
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
