package com.example.game

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class BrickGameApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("brick_game", MODE_PRIVATE)
        val themeMode = prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(themeMode)
    }
}
