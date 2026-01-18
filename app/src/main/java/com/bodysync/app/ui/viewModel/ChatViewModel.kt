package com.bodysync.app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodysync.app.firebase.FirebaseChatService
import com.bodysync.app.firebase.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val service: FirebaseChatService = FirebaseChatService()
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    fun load() {
        viewModelScope.launch {
            _messages.value = service.loadMessages()
        }
    }

    fun send(text: String) {
        viewModelScope.launch {
            service.sendMessage(text)
            load()
        }
    }
}
