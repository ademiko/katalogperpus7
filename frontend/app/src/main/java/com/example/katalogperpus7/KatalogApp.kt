package com.example.katalogperpus7

import android.app.Application
import com.example.katalogperpus7.data.session.SessionManager

class KatalogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionManager.init(this)
    }
}
