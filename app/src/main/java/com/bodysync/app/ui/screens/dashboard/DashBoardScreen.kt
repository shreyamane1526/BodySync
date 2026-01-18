package com.bodysync.app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.bodysync.app.navigation.Routes
import com.bodysync.app.ui.components.BottomNavBar
import com.bodysync.app.ui.components.MetricsChip

@Composable
fun DashBoardScreen(navController: NavHostController) {

    Column(modifier = Modifier.fillMaxSize()) {

        // header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Your Journey")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricsChip("Streak: 5d")
                MetricsChip("XP: 240")
                MetricsChip("Goal: Muscle")
            }
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text("Dashboard Summary Coming Phase‑2")
        }

        BottomNavBar(
            navController = navController,
            currentRoute = Routes.DASHBOARD
        )
    }
}
