package com.bodysync.app.firebase

import com.bodysync.app.data.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object AuthManager {
    private val auth = FirebaseAuth.getInstance()
    private fun db() = FirebaseFirestore.getInstance()

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    fun getUserId(): String? = auth.currentUser?.uid
    
    fun getEmail(): String? = auth.currentUser?.email

    fun register(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // set initial lastLogin
                    val uid = auth.currentUser?.uid
                    val now = System.currentTimeMillis()
                    uid?.let { id ->
                        db().collection("users").document(id).set(mapOf("email" to email, "lastLogin" to now), SetOptions.merge())
                    }
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun login(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // update lastLogin
                    val uid = auth.currentUser?.uid
                    val now = System.currentTimeMillis()
                    uid?.let { id ->
                        db().collection("users").document(id).set(mapOf("lastLogin" to now, "email" to email), SetOptions.merge())
                    }
                    onResult(true, null)
                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun logout(onComplete: () -> Unit) {
        auth.signOut()
        onComplete()
    }

    fun saveUserProfile(user: UserModel, onResult: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        val now = System.currentTimeMillis()
        val userWithTimestamps = user.copy(uid = uid, createdAt = if (user.createdAt == 0L) now else user.createdAt, updatedAt = now)
        db().collection("users").document(uid).set(userWithTimestamps)
            .addOnCompleteListener { onResult(it.isSuccessful) }
    }
    
    fun getUserProfile(onResult: (UserModel?) -> Unit) {
        val uid = auth.currentUser?.uid ?: return onResult(null)
        db().collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                onResult(document.toObject(UserModel::class.java))
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}
