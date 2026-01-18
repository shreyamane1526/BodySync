package com.bodysync.app.ui.screens.goal

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.navigation.Routes
import com.bodysync.app.firebase.AuthManager
import com.bodysync.app.ui.theme.Primary
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun GoalSelectionScreen(navController: NavHostController) {
    val context = LocalContext.current
    var selectedGoal by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val goals = listOf(
        GoalOption("Weight Loss", "Burn fat & get lean", Icons.Default.DirectionsRun, Color(0xFFFF5722)),
        GoalOption("Weight Gain", "Bulk up & get stronger", Icons.Default.Add, Color(0xFF2196F3)),
        GoalOption("Muscle Gain", "Tone up & build mass", Icons.Default.FitnessCenter, Color(0xFF9C27B0))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        
        Text(
            text = "Choose Your Path",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Text(
            text = "This will customize your diet and levels",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp, bottom = 40.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            goals.forEach { goal ->
                GoalCard(
                    goal = goal,
                    isSelected = selectedGoal == goal.title,
                    onClick = { selectedGoal = goal.title }
                )
            }
        }

        Spacer(Modifier.weight(1f))

        if (isLoading) {
            CircularProgressIndicator(color = Primary)
        } else {
            Button(
                onClick = {
                    if (selectedGoal != null) {
                        isLoading = true
                        val uid = AuthManager.getUserId() ?: return@Button
                        FirebaseFirestore.getInstance().collection("users").document(uid)
                            .update("goal", selectedGoal)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    navController.navigate(Routes.DASHBOARD) {
                                        popUpTo(Routes.GOAL) { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, "Failed to save goal", Toast.LENGTH_SHORT).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Please select a goal", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedGoal != null) Primary else Color.Gray
                )
            ) {
                Text("Confirm Path", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun GoalCard(
    goal: GoalOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Primary else Color.Transparent
    val backgroundColor = if (isSelected) Primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .border(2.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(if (isSelected) 8.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(goal.color.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(goal.icon, contentDescription = null, tint = goal.color, modifier = Modifier.size(28.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(goal.subtitle, color = Color.Gray, fontSize = 14.sp)
            }

            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Primary)
            }
        }
    }
}

data class GoalOption(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)
