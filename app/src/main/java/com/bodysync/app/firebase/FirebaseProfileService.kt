package com.bodysync.app.firebase

import com.bodysync.app.domain.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseProfileService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private fun users() = db.collection("users")

    suspend fun saveProfile(user: UserModel) {
        val uid = auth.currentUser?.uid ?: return
        users().document(uid).set(user).await()
    }

    suspend fun saveGoal(goal: String) {
        val uid = auth.currentUser?.uid ?: return
        users().document(uid).update("goal", goal).await()
    }
}
