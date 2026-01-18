package com.bodysync.app.firebase

import com.bodysync.app.domain.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseUserService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun usersCollection() = db.collection("users")

    suspend fun saveUserProfile(profile: UserModel) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection().document(uid).set(profile).await()
    }

    suspend fun getUserProfile(): UserModel? {
        val uid = auth.currentUser?.uid ?: return null
        val snapshot = usersCollection().document(uid).get().await()
        return snapshot.toObject(UserModel::class.java)
    }

    suspend fun getLeaderboard() =
        usersCollection()
            .orderBy("xp")
            .get()
            .await()
            .toObjects(UserModel::class.java)
}
