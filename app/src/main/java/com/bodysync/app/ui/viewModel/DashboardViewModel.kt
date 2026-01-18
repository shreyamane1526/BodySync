package com.bodysync.app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodysync.app.data.repository.UserRepository
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repo: UserRepository = UserRepository()
) : ViewModel() {

    var xp = 0
    var streak = 0

    fun load() {
        viewModelScope.launch {
            val user = repo.getProfile()
            xp = user?.xp ?: 0
            streak = user?.streak ?: 0
        }
    }
}
