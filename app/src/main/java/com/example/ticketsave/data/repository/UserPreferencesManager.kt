package com.example.ticketsave.data.repository

import android.content.Context
import android.util.Log
import com.example.ticketsave.data.model.User

class UserPreferencesManager(context: Context) {

    private val prefs = context.getSharedPreferences("ticketsave_user_preferences_v2", Context.MODE_PRIVATE)

    fun saveFavoriteIds(ids: Set<String>) {
        try {
            prefs.edit().putStringSet("favorite_ids", ids.toSet()).apply()
            Log.d("UserPrefs", "Đã lưu ${ids.size} vé yêu thích vào SharedPreferences!")
        } catch (e: Exception) {
            Log.e("UserPrefs", "Lỗi lưu favorite_ids: ${e.localizedMessage}", e)
        }
    }

    fun getFavoriteIds(): Set<String> {
        return try {
            val saved = prefs.getStringSet("favorite_ids", emptySet()) ?: emptySet()
            saved.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    fun saveUserProfile(user: User) {
        try {
            val emailKey = user.email.lowercase().trim().ifBlank { "guest" }
            prefs.edit().apply {
                putString("user_name", user.name)
                putString("user_email", user.email)
                putString("user_phone", user.phone)
                putString("user_address", user.address)
                putString("user_avatar_emoji", user.avatarEmoji)
                putString("user_avatar_url", user.avatarUrl)
                putString("user_member_tier", user.memberTier)
                putBoolean("user_is_logged_in", user.isLoggedIn)

                // Save per-account specifically
                putString("user_address_$emailKey", user.address)
                putString("user_name_$emailKey", user.name)
                putString("user_phone_$emailKey", user.phone)
                putString("user_avatar_url_$emailKey", user.avatarUrl)
                apply()
            }
            Log.d("UserPrefs", "Đã lưu hồ sơ người dùng '${user.name}' (Địa chỉ: ${user.address}) vào SharedPreferences!")
        } catch (e: Exception) {
            Log.e("UserPrefs", "Lỗi lưu user profile: ${e.localizedMessage}", e)
        }
    }

    fun getUserProfile(email: String = ""): User {
        val emailKey = email.lowercase().trim().ifBlank { 
            prefs.getString("user_email", "")?.lowercase()?.trim().takeIf { !it.isNullOrBlank() } ?: "guest"
        }
        
        val name = prefs.getString("user_name_$emailKey", prefs.getString("user_name", "Khách Ẩn Danh")) ?: "Khách Ẩn Danh"
        val userEmail = prefs.getString("user_email", email.ifBlank { "guest@ticketsave.vn" }) ?: "guest@ticketsave.vn"
        val phone = prefs.getString("user_phone_$emailKey", prefs.getString("user_phone", "")) ?: ""
        val address = prefs.getString("user_address_$emailKey", prefs.getString("user_address", "")) ?: ""
        val emoji = prefs.getString("user_avatar_emoji", "👤") ?: "👤"
        val url = prefs.getString(
            "user_avatar_url_$emailKey",
            prefs.getString("user_avatar_url", "")
        ) ?: ""
        val tier = prefs.getString("user_member_tier", "Thành viên Mới") ?: "Thành viên Mới"
        val isLoggedIn = prefs.getBoolean("user_is_logged_in", false)
        return User(
            name = name,
            email = userEmail,
            phone = phone,
            address = address,
            avatarEmoji = emoji,
            avatarUrl = url,
            memberTier = tier,
            isLoggedIn = isLoggedIn
        )
    }

    fun saveBackgroundTheme(themeId: String, wallpaperUrl: String = "") {
        try {
            prefs.edit().apply {
                putString("bg_theme_id", themeId)
                putString("bg_wallpaper_url", wallpaperUrl)
                apply()
            }
            Log.d("UserPrefs", "Đã lưu theme nền màn hình: $themeId, wallpaper: $wallpaperUrl")
        } catch (e: Exception) {
            Log.e("UserPrefs", "Lỗi lưu background theme", e)
        }
    }

    fun getBackgroundTheme(): Pair<String, String> {
        val themeId = prefs.getString("bg_theme_id", "THEME_DEFAULT") ?: "THEME_DEFAULT"
        val wallpaperUrl = prefs.getString("bg_wallpaper_url", "") ?: ""
        return Pair(themeId, wallpaperUrl)
    }

    fun saveDarkMode(enabled: Boolean) {
        try {
            prefs.edit().putBoolean("is_dark_mode", enabled).apply()
            Log.d("UserPrefs", "Đã lưu dark mode: $enabled")
        } catch (e: Exception) {
            Log.e("UserPrefs", "Lỗi lưu dark mode", e)
        }
    }

    fun getDarkMode(): Boolean {
        return prefs.getBoolean("is_dark_mode", false)
    }
}
