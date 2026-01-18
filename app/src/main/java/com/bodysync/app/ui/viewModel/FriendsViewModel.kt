package com.bodysync.app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodysync.app.data.repository.FriendsRepository
import com.bodysync.app.domain.model.FriendModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FriendsViewModel(
    private val repo: FriendsRepository = FriendsRepository()
) : ViewModel() {

    private val _friends = MutableStateFlow<List<FriendModel>>(emptyList())
    val friends: StateFlow<List<FriendModel>> = _friends

    private val _searchResults = MutableStateFlow<List<FriendModel>>(emptyList())
    val searchResults: StateFlow<List<FriendModel>> = _searchResults

    fun loadFriends() {
        viewModelScope.launch {
            _friends.value = repo.friends()
        }
    }

    fun search(name: String) {
        viewModelScope.launch {
            _searchResults.value = repo.search(name)
        }
    }

    fun addFriend(uid: String, name: String) {
        viewModelScope.launch {
            repo.addFriend(uid, name)
            loadFriends()
        }
    }
}
