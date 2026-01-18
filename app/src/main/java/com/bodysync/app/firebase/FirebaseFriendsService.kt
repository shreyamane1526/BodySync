package com.bodysync.app.firebase

import com.bodysync.app.domain.model.FriendModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseFriendsService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun friendsCollection(uid: String) =
        db.collection("users").document(uid).collection("friends")

    suspend fun addFriend(friendUid: String, friendName: String) {
        val uid = auth.currentUser?.uid ?: return
        val friend = FriendModel(friendUid, friendName, 0)
        friendsCollection(uid).document(friendUid).set(friend).await()
    }

    suspend fun getFriends(): List<FriendModel> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        val result = friendsCollection(uid).get().await()
        return result.toObjects(FriendModel::class.java)
    }

    suspend fun searchUserByName(name: String): List<FriendModel> {
        val result = db.collection("users")
            .whereEqualTo("name", name)
            .get()
            .await()

        return result.map {
            FriendModel(
                uid = it.getString("uid") ?: "",
                name = it.getString("name") ?: "",
                progress = it.getLong("xp")?.toInt() ?: 0
            )
        }
    }
}
