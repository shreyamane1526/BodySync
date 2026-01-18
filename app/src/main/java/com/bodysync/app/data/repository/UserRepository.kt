package com.bodysync.app.data.repository

import com.bodysync.app.domain.model.UserModel
import com.bodysync.app.firebase.FirebaseUserService

class UserRepository(
    private val userService: FirebaseUserService = FirebaseUserService()
) {

    suspend fun saveProfile(user: UserModel) =
        userService.saveUserProfile(user)

    suspend fun getProfile() =
        userService.getUserProfile()

    suspend fun leaderboard() =
        userService.getLeaderboard()
}
