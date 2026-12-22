package com.example.katalogperpus7.data.session

import android.content.Context
import android.content.SharedPreferences

/**
 * Menyimpan sesi admin. Pengunjung tidak punya sesi (tidak ada token).
 * Peran yang sebenarnya tetap dicek server lewat token; ini hanya menentukan tampilan.
 */
object SessionManager {

    private const val PREF_NAME = "katalogperpus_session"
    private const val KEY_TOKEN = "admin_token"
    private const val KEY_EXPIRES_AT = "admin_expires_at" // detik sejak epoch

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    /** Token admin bila masih berlaku; null untuk pengunjung atau sesi yang sudah berakhir. */
    val adminToken: String?
        get() {
            if (!::prefs.isInitialized) return null
            val token = prefs.getString(KEY_TOKEN, null) ?: return null
            val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
            if (System.currentTimeMillis() / 1000 >= expiresAt) {
                logout()
                return null
            }
            return token
        }

    val isAdmin: Boolean
        get() = adminToken != null

    fun saveAdmin(token: String, expiresAtSeconds: Long) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_EXPIRES_AT, expiresAtSeconds)
            .apply()
    }

    fun logout() {
        if (!::prefs.isInitialized) return
        prefs.edit().remove(KEY_TOKEN).remove(KEY_EXPIRES_AT).apply()
    }
}
