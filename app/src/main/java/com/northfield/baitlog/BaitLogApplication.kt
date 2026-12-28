package com.northfield.baitlog

import android.app.Application
import com.google.firebase.FirebaseApp
import com.northfield.baitlog.shortcuts.DynamicShortcutManager

class BaitLogApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
        DynamicShortcutManager.publishMixShortcuts(this)
    }
}
