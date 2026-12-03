package com.example.ticketsave.data.repository

import android.content.Context
import android.util.Log
import com.example.ticketsave.data.db.LocalDatabaseManager
import com.google.firebase.auth.FirebaseAuth

object SessionManager {

    const val INACTIVITY_LIMIT_MS = 7L * 24 * 60 * 60 * 1000L // 7 Ngày tính theo millisecond

    fun checkAndHandleSessionTimeout(context: Context, nowMs: Long = System.currentTimeMillis()): Boolean {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser ?: return false // Chưa đăng nhập

        val localDb = LocalDatabaseManager(context)
        val lastActive = localDb.getLastActiveAt()

        if (lastActive > 0L && (nowMs - lastActive) >= INACTIVITY_LIMIT_MS) {
            auth.signOut()
            localDb.clearSession()
            Log.w("SessionManager", "Đã tự động đăng xuất do tài khoản không hoạt động quá 7 ngày!")
            return true // Đã tự đăng xuất do quá hạn
        }

        localDb.updateLastActiveAt(nowMs)
        return false // Phiên còn hiệu lực
    }

    fun updateLastActiveAt(context: Context, nowMs: Long = System.currentTimeMillis()) {
        try {
            val localDb = LocalDatabaseManager(context)
            localDb.updateLastActiveAt(nowMs)
            Log.d("SessionManager", "Cập nhật last_active_at = $nowMs")
        } catch (e: Exception) {
            Log.e("SessionManager", "Lỗi cập nhật last_active_at: ${e.localizedMessage}", e)
        }
    }
}
