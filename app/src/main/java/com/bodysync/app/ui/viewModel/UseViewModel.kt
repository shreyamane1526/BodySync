package com.bodysync.app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodysync.app.data.repository.UserRepository
import com.bodysync.app.domain.model.UserModel
import kotlinx.coroutines.launch

class UserViewModel(
    private val repo: UserRepository = UserRepository()
) : ViewModel() {

    var profile: UserModel? = null

    fun loadProfile() {
        viewModelScope.launch {
            profile = repo.getProfile()
        }
    }

    fun saveProfile(user: UserModel) {
        viewModelScope.launch {
            repo.saveProfile(user)
        }
    }
}
