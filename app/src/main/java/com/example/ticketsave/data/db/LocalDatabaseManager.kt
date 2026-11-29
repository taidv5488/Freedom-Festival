package com.example.ticketsave.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.google.gson.Gson

class LocalDatabaseManager(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ticketsave_local.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_TICKETS = "local_tickets"
        private const val TABLE_BOOKINGS = "local_bookings"
        private const val TABLE_REVIEWS = "local_reviews"
    }

    private val gsonObj = Gson()

    override fun onCreate(db: SQLiteDatabase) {
        val createTicketsTable = """
            CREATE TABLE $TABLE_TICKETS (
                id TEXT PRIMARY KEY,
                title TEXT,
                category TEXT,
                location TEXT,
                date TEXT,
                time TEXT,
                price REAL,
                originalPrice REAL,
                description TEXT,
                json_data TEXT
            )
        """.trimIndent()

        val createBookingsTable = """
            CREATE TABLE $TABLE_BOOKINGS (
                bookingId TEXT PRIMARY KEY,
                ticketId TEXT,
                ticketTitle TEXT,
                quantity INTEGER,
                packageName TEXT,
                totalPrice REAL,
                bookingTime TEXT,
                status TEXT,
                qrCodeData TEXT,
                json_data TEXT
            )
        """.trimIndent()

        val createReviewsTable = """
            CREATE TABLE $TABLE_REVIEWS (
                reviewId TEXT PRIMARY KEY,
                ticketId TEXT,
                userName TEXT,
                userAvatar TEXT,
                rating REAL,
                date TEXT,
                comment TEXT,
                json_data TEXT
            )
        """.trimIndent()

        db.execSQL(createTicketsTable)
        db.execSQL(createBookingsTable)
        db.execSQL(createReviewsTable)
        Log.d("LocalDB", "Đã khởi tạo CSDL SQLite nội địa (Tickets, Bookings & Reviews) thành công!")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TICKETS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REVIEWS")
        onCreate(db)
    }

    // Save ticket to local SQLite DB
    fun insertOrUpdateTicket(ticket: Ticket) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("id", ticket.id)
                put("title", ticket.title)
                put("category", ticket.category)
                put("location", ticket.location)
                put("date", ticket.date)
                put("time", ticket.time)
                put("price", ticket.price)
                put("originalPrice", ticket.originalPrice)
                put("description", ticket.description)
                put("json_data", gsonObj.toJson(ticket))
            }
            db.insertWithOnConflict(TABLE_TICKETS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            Log.d("LocalDB", "Đã lưu vé '${ticket.title}' vào CSDL SQLite local!")
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi lưu vé SQLite local: ${e.localizedMessage}", e)
        }
    }

    // Save booking to local SQLite DB
    fun insertBooking(bookedTicket: BookedTicket) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("bookingId", bookedTicket.bookingId)
                put("ticketId", bookedTicket.ticket.id)
                put("ticketTitle", bookedTicket.ticket.title)
                put("quantity", bookedTicket.quantity)
                put("packageName", bookedTicket.packageName)
                put("totalPrice", bookedTicket.totalPrice)
                put("bookingTime", bookedTicket.bookingTime)
                put("status", bookedTicket.status)
                put("qrCodeData", bookedTicket.qrCodeData)
                put("json_data", gsonObj.toJson(bookedTicket))
            }
            db.insertWithOnConflict(TABLE_BOOKINGS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            Log.d("LocalDB", "Đã lưu đơn vé '${bookedTicket.bookingId}' vào CSDL SQLite local!")
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi lưu đơn vé SQLite local: ${e.localizedMessage}", e)
        }
    }

    // Save review to local SQLite DB
    fun insertReview(ticketId: String, review: TicketReview) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("reviewId", review.reviewId)
                put("ticketId", ticketId)
                put("userName", review.userName)
                put("userAvatar", review.userAvatar)
                put("rating", review.rating)
                put("date", review.date)
                put("comment", review.comment)
                put("json_data", gsonObj.toJson(review))
            }
            db.insertWithOnConflict(TABLE_REVIEWS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            Log.d("LocalDB", "Đã lưu đánh giá '${review.reviewId}' vào CSDL SQLite local!")
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi lưu đánh giá SQLite local: ${e.localizedMessage}", e)
        }
    }

    // Get all booked tickets from local SQLite DB
    fun getAllLocalBookings(): List<BookedTicket> {
        val bookings = mutableListOf<BookedTicket>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT json_data FROM $TABLE_BOOKINGS ORDER BY bookingTime DESC", null)
            cursor.use { c ->
                while (c.moveToNext()) {
                    val json = c.getString(0)
                    if (!json.isNullOrBlank()) {
                        val booked = gsonObj.fromJson(json, BookedTicket::class.java)
                        bookings.add(booked)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi đọc danh sách đơn vé SQLite local: ${e.localizedMessage}", e)
        }
        return bookings
    }

    // Get all reviews for a ticket from local SQLite DB
    fun getLocalReviewsForTicket(ticketId: String): List<TicketReview> {
        val reviews = mutableListOf<TicketReview>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT json_data FROM $TABLE_REVIEWS WHERE ticketId = ?", arrayOf(ticketId))
            cursor.use { c ->
                while (c.moveToNext()) {
                    val json = c.getString(0)
                    if (!json.isNullOrBlank()) {
                        reviews.add(gsonObj.fromJson(json, TicketReview::class.java))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi đọc đánh giá SQLite local: ${e.localizedMessage}", e)
        }
        return reviews
    }
}
