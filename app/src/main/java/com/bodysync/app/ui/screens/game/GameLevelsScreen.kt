package com.bodysync.app.ui.screens.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameLevelsScreen(navController: NavHostController) {
    val levels = listOf(
        LevelData(1, "The Beginning", "Lose 2kg", true, "10 Days"),
        LevelData(2, "Consistent Crusher", "Lose 5kg", false, "15 Days"),
        LevelData(3, "Weight Warrior", "Lose 10kg", false, "20 Days"),
        LevelData(4, "Elite Athlete", "Lose 20kg", false, "30 Days"),
        LevelData(5, "BodySync Master", "Lose 30kg", false, "50 Days")
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Your Fitness Quest") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    "Total Goal: 30kg Loss",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = 0.1f,
                    modifier = Modifier.fillMaxWidth().height(12.dp),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Spacer(Modifier.height(32.dp))
            }

            items(levels) { level ->
                LevelItem(level)
            }
        }
    }
}

@Composable
fun LevelItem(level: LevelData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Level Circle
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(
                    if (level.isUnlocked) Primary else Color.Gray.copy(alpha = 0.3f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (level.isUnlocked) {
                Text("${level.id}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            } else {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White)
            }
        }

        // Level Info
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (level.isUnlocked) MaterialTheme.colorScheme.surfaceVariant else Color.LightGray.copy(alpha = 0.1f)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(level.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(level.target, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Time Limit: ${level.timeLimit}", fontSize = 12.sp, color = Color.Gray)
                    if (level.isUnlocked) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

data class LevelData(
    val id: Int,
    val title: String,
    val target: String,
    val isUnlocked: Boolean,
    val timeLimit: String
)
