package com.bodysync.app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodysync.app.data.repository.UserRepository
import com.bodysync.app.domain.model.LeaderboardEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LeaderboardViewModel(
    private val repo: UserRepository = UserRepository()
) : ViewModel() {

    private val _ranks = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val ranks: StateFlow<List<LeaderboardEntry>> = _ranks

    fun load() {
        viewModelScope.launch {
            val list = repo.leaderboard()
            val sorted = list.sortedByDescending { it.xp }
                .mapIndexed { index, user ->
                    LeaderboardEntry(
                        uid = user.uid,
                        name = user.name,
                        xp = user.xp,
                        rank = index + 1
                    )
                }
            _ranks.value = sorted
        }
    }
}
