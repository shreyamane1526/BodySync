package com.bodysync.app.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class ChatMessage(
    val from: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class FirebaseChatService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun chatCollection() = db.collection("chat")

    suspend fun sendMessage(text: String) {
        val uid = auth.currentUser?.uid ?: return
        chatCollection().add(ChatMessage(uid, text)).await()
    }

    suspend fun loadMessages(): List<ChatMessage> {
        val result = chatCollection()
            .orderBy("timestamp")
            .get()
            .await()

        return result.toObjects(ChatMessage::class.java)
    }
}
