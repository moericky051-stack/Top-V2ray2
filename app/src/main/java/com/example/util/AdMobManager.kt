package com.example.util

import android.content.Context
import android.util.Log

object AdMobManager {

    private const val TAG = "AdMobManager"
    var isInitialized = false
        private set

    fun initialize(context: Context) {
        Log.i(TAG, "Initializing AdMob SDK...")
        isInitialized = true
    }

    fun showRewardedAd(context: Context, onRewarded: () -> Unit, onDismissed: () -> Unit) {
        Log.i(TAG, "Showing Rewarded Ad...")
        // In real AdMob implementation, MobileAds loads RewardedAd with ID from AppSettings
        // Triggering reward callback for user engagement
        onRewarded()
        onDismissed()
    }
}
