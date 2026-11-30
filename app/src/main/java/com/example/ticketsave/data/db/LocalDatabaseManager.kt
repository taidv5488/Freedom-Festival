package com.example.ticketsave.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.ticketsave.data.model.BookedTicket
import com.example.ticketsave.data.model.Ticket
import com.example.ticketsave.data.model.TicketReview
import com.example.ticketsave.data.model.User
import com.google.gson.Gson

class LocalDatabaseManager(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ticketsave_local.db"
        private const val DATABASE_VERSION = 3

        private const val TABLE_TICKETS = "local_tickets"
        private const val TABLE_BOOKINGS = "local_bookings"
        private const val TABLE_REVIEWS = "local_reviews"
        private const val TABLE_SESSION_META = "session_meta"
        private const val KEY_LAST_ACTIVE_AT = "last_active_at"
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

        val createSessionMetaTable = """
            CREATE TABLE $TABLE_SESSION_META (
                meta_key TEXT PRIMARY KEY,
                meta_value TEXT
            )
        """.trimIndent()

        db.execSQL(createTicketsTable)
        db.execSQL(createBookingsTable)
        db.execSQL(createReviewsTable)
        db.execSQL(createSessionMetaTable)
        Log.d("LocalDB", "Đã khởi tạo CSDL SQLite nội địa (Tickets, Bookings, Reviews & Session Meta) thành công!")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 3) {
            val createSessionMetaTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_SESSION_META (
                    meta_key TEXT PRIMARY KEY,
                    meta_value TEXT
                )
            """.trimIndent()
            db.execSQL(createSessionMetaTable)
        }
    }

    fun updateLastActiveAt(timestamp: Long = System.currentTimeMillis()) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("meta_key", KEY_LAST_ACTIVE_AT)
                put("meta_value", timestamp.toString())
            }
            db.insertWithOnConflict(TABLE_SESSION_META, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            Log.d("LocalDB", "Đã cập nhật thời gian hoạt động last_active_at: $timestamp")
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi cập nhật last_active_at: ${e.localizedMessage}", e)
        }
    }

    fun getLastActiveAt(): Long {
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT meta_value FROM $TABLE_SESSION_META WHERE meta_key = ?", arrayOf(KEY_LAST_ACTIVE_AT))
            cursor.use { c ->
                if (c.moveToFirst()) {
                    return c.getString(0)?.toLongOrNull() ?: 0L
                }
            }
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi đọc last_active_at: ${e.localizedMessage}", e)
        }
        return 0L
    }

    fun clearSession() {
        try {
            val db = writableDatabase
            db.delete(TABLE_SESSION_META, "meta_key = ?", arrayOf(KEY_LAST_ACTIVE_AT))
            Log.d("LocalDB", "Đã xóa phiên làm việc tạm (Session Meta Cleared)")
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi xóa session_meta: ${e.localizedMessage}", e)
        }
    }

    fun saveLocalUserProfile(user: User) {
        try {
            val db = writableDatabase
            val values = ContentValues().apply {
                put("meta_key", "user_profile_json")
                put("meta_value", gsonObj.toJson(user))
            }
            db.insertWithOnConflict(TABLE_SESSION_META, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            Log.d("LocalDB", "Đã lưu hồ sơ cá nhân vào SQLite local!")
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi lưu user profile local: ${e.localizedMessage}", e)
        }
    }

    fun getLocalUserProfile(): User? {
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT meta_value FROM $TABLE_SESSION_META WHERE meta_key = ?", arrayOf("user_profile_json"))
            cursor.use { c ->
                if (c.moveToFirst()) {
                    val json = c.getString(0)
                    if (!json.isNullOrBlank()) {
                        return gsonObj.fromJson(json, User::class.java)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi đọc user profile local: ${e.localizedMessage}", e)
        }
        return null
    }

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

    fun getAllLocalReviewsMap(): Map<String, List<TicketReview>> {
        val reviewMap = mutableMapOf<String, MutableList<TicketReview>>()
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT ticketId, json_data FROM $TABLE_REVIEWS", null)
            cursor.use { c ->
                while (c.moveToNext()) {
                    val ticketId = c.getString(0)
                    val json = c.getString(1)
                    if (!ticketId.isNullOrBlank() && !json.isNullOrBlank()) {
                        val review = gsonObj.fromJson(json, TicketReview::class.java)
                        reviewMap.getOrPut(ticketId) { mutableListOf() }.add(review)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("LocalDB", "Lỗi đọc map reviews local: ${e.localizedMessage}", e)
        }
        return reviewMap
    }
}
