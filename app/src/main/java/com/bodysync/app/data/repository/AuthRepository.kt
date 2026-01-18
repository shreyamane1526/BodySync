package com.bodysync.app.data.repository

import com.bodysync.app.firebase.FirebaseAuthService

class AuthRepository(
    private val authService: FirebaseAuthService = FirebaseAuthService()
) {

    suspend fun login(email: String, password: String) =
        authService.login(email, password)

    suspend fun register(email: String, password: String) =
        authService.register(email, password)

    fun logout() =
        authService.logout()

    val currentUid: String?
        get() = authService.currentUid
}

