package com.bodysync.app.data.repository

import com.bodysync.app.firebase.FirebaseFriendsService

class FriendsRepository(
    private val service: FirebaseFriendsService = FirebaseFriendsService()
) {

    suspend fun addFriend(uid: String, name: String) =
        service.addFriend(uid, name)

    suspend fun friends() =
        service.getFriends()

    suspend fun search(name: String) =
        service.searchUserByName(name)
}
