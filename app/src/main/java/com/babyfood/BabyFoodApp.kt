package com.babyfood

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BabyFoodApp : Application() {

    companion object {
        private const val TAG = "BabyFoodApp"
        var isInitialized = false
    }

    override fun onCreate() {
        super.onCreate()
        try {
            Log.d(TAG, "BabyFoodApp onCreate started")
            isInitialized = true
            Log.d(TAG, "BabyFoodApp onCreate completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "BabyFoodApp onCreate failed", e)
            isInitialized = false
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        isInitialized = false
        Log.d(TAG, "BabyFoodApp terminated")
    }
}
