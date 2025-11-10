package com.example.onlinestore.data

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("online_store_prefs", Context.MODE_PRIVATE)

    fun saveUserId(id: Long) {
        prefs.edit().putLong("user_id", id).apply()
    }

    fun getUserId(): Long {
        return prefs.getLong("user_id", -1)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
