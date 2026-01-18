package com.bodysync.app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodysync.app.domain.model.UserModel
import com.bodysync.app.firebase.FirebaseProfileService
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val service: FirebaseProfileService = FirebaseProfileService()
) : ViewModel() {

    fun saveProfile(user: UserModel, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            service.saveProfile(user)
            onSaved()
        }
    }

    fun saveGoal(goal: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            service.saveGoal(goal)
            onSaved()
        }
    }
}
