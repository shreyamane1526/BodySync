package com.bodysync.app.ui.screens.leaderboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun LeaderboardScreen(nav: NavHostController) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Leaderboard")
        Text("Phase‑2: XP ranking + goals + streaks")
    }
}
