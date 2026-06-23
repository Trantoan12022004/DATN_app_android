package com.example.do_an_tot_nghiep.helper

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "user_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_NAME = "user_name"

        private const val KEY_USER_DOB = "user_dob"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_CONFIRMED_APPOINTMENTS = "confirmed_appointments"
        private const val KEY_PHONE = "phone"
    }

    // Lưu phiên đăng nhập
    fun saveLoginSession(userId: Int, phone: String, fullName: String?, avatarUrl: String?, confirmedAppointments: Int? = 0, dob: String?) {
        val editor = prefs.edit()
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USER_PHONE, phone)
        editor.putString(KEY_USER_NAME, fullName)
        editor.putString(KEY_AVATAR_URL, avatarUrl)
        editor.putInt(KEY_CONFIRMED_APPOINTMENTS, confirmedAppointments ?: 0)
        editor.putString(KEY_USER_DOB, dob)
        editor.apply()
    }

    // Kiểm tra đã đăng nhập chưa
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    // Lấy thông tin toàn cục
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getUserPhone(): String? = prefs.getString(KEY_USER_PHONE, null)
    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)
    fun getAvatarUrl(): String? = prefs.getString(KEY_AVATAR_URL, null)
    fun getUserDob(): String? = prefs.getString(KEY_USER_DOB, null)
    fun getConfirmedAppointments(): Int = prefs.getInt(KEY_CONFIRMED_APPOINTMENTS, 0)

    // Đăng xuất
    fun logout() {
        val editor = prefs.edit()
        editor.remove(KEY_IS_LOGGED_IN)
        editor.remove(KEY_USER_ID)
        editor.remove(KEY_USER_NAME)
        editor.remove(KEY_USER_DOB)
        editor.remove(KEY_AVATAR_URL)
        editor.remove(KEY_CONFIRMED_APPOINTMENTS)
        // KEY_USER_PHONE không bị xóa ở đây
        editor.apply()
    }
    fun clearSavedPhone() {
        val editor = prefs.edit()
        editor.remove(KEY_USER_PHONE)
        editor.apply()
    }
}