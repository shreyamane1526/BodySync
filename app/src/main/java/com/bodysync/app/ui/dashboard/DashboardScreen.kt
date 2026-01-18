package com.bodysync.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.navigation.Routes
import com.bodysync.app.ui.components.BodySyncCard
import com.bodysync.app.ui.components.BottomNavBar
import com.bodysync.app.ui.theme.Primary
import com.bodysync.app.firebase.AuthManager
import com.bodysync.app.data.model.UserModel

@Composable
fun DashboardScreen(
    navController: NavHostController,
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    var userProfile by remember { mutableStateOf<UserModel?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        AuthManager.getUserProfile { user ->
            userProfile = user
            isLoading = false
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(navController, currentRoute = Routes.DASHBOARD)
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Header Section - Figma Style Gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Primary, Primary.copy(alpha = 0.7f))
                            ),
                            shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 48.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Hello, ${userProfile?.name?.split(" ")?.get(0) ?: "Athlete"}!",
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Goal: ${userProfile?.goal ?: "Not Set"}",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            ) {
                                Icon(
                                    imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Gamified Progress Card
                    BodySyncCard(Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Level ${userProfile?.level ?: 1}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("${userProfile?.currentXp ?: 0} XP", color = Primary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = 0.4f, // Dynamic progress later
                                modifier = Modifier.fillMaxWidth().height(10.dp),
                                color = Primary,
                                trackColor = Primary.copy(alpha = 0.1f),
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                    }

                    Text("Quick Tools", fontWeight = FontWeight.Bold, fontSize = 22.sp)

                    // Figma-style Tool Grid
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Food Scan",
                            icon = Icons.Default.QrCodeScanner,
                            color = Color(0xFF673AB7),
                            onClick = { navController.navigate(Routes.FOOD) }
                        )
                        ToolCard(
                            modifier = Modifier.weight(1f),
                            title = "AI Coach",
                            icon = Icons.Default.Chat,
                            color = Color(0xFF00BCD4),
                            onClick = { navController.navigate(Routes.CHAT) }
                        )
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Workouts",
                            icon = Icons.Default.FitnessCenter,
                            color = Color(0xFFFF9800),
                            onClick = { navController.navigate(Routes.EXERCISE) }
                        )
                        ToolCard(
                            modifier = Modifier.weight(1f),
                            title = "Quests",
                            icon = Icons.Default.Gamepad,
                            color = Color(0xFFE91E63),
                            onClick = { navController.navigate(Routes.GAME_LEVELS) }
                        )
                    }

                    // Friends/Leaderboard CTA
                    Button(
                        onClick = { navController.navigate(Routes.LEADERBOARD) },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text("Global Leaderboard", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun ToolCard(
    modifier: Modifier,
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
