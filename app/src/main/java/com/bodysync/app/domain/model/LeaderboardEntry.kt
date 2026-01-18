package com.bodysync.app.domain.model

data class LeaderboardEntry(
    val uid: String = "",
    val name: String = "",
    val xp: Int = 0,
    val rank: Int = 0
)
