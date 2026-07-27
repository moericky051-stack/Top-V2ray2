package com.example.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class UserProfile(
    val uid: String = "guest_user_101",
    val email: String = "free.user@topv2ray.com",
    val isVip: Boolean = true,
    val subscriptionExpiry: String = "2027-12-31"
)

object FirebaseAuthManager {
    private val _userProfile = MutableStateFlow<UserProfile?>(UserProfile())
    val userProfile: StateFlow<UserProfile?> = _userProfile

    fun signInGuest() {
        _userProfile.value = UserProfile()
    }

    fun signOut() {
        _userProfile.value = null
    }
}
