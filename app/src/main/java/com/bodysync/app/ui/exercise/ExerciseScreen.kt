package com.bodysync.app.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.navigation.Routes
import com.bodysync.app.ui.components.BottomNavBar
import com.bodysync.app.firebase.AuthManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(navController: NavHostController) {
    val categories = listOf(
        ExerciseCategory("Weight Loss", "Cardio & Fat Burn", Icons.Default.DirectionsRun, Color(0xFFFF5722)),
        ExerciseCategory("Weight Gain", "Strength & Mass", Icons.Default.FitnessCenter, Color(0xFF2196F3)),
        ExerciseCategory("Height Increase", "Stretching & Posture", Icons.Default.Height, Color(0xFF4CAF50)),
        ExerciseCategory("AI Form Check", "Real-time AI Guidance", Icons.Default.Psychology, Color(0xFF9C27B0))
    )

    var selectedExercise by remember { mutableStateOf<String?>("Push-ups") }
    var duration by remember { mutableStateOf(10) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Exercise Lab", fontWeight = FontWeight.Bold) })
        },
        bottomBar = {
            BottomNavBar(navController, currentRoute = Routes.EXERCISE)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp)) {
            Text(
                "Choose Your Path",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(categories) { category ->
                    ExerciseCategoryCard(category)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Simple exercise logging UI
            OutlinedTextField(
                value = selectedExercise ?: "Push-ups",
                onValueChange = { selectedExercise = it },
                label = { Text("Exercise name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = duration.toString(),
                    onValueChange = { duration = it.toIntOrNull() ?: duration },
                    label = { Text("Duration (min)") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    // log exercise
                    val uid = AuthManager.getUserId() ?: return@Button
                    val db = FirebaseFirestore.getInstance()
                    val calories = (duration * 5) // simple calories estimate
                    val points = (calories / 5)
                    val log = mapOf(
                        "exerciseId" to UUID.randomUUID().toString(),
                        "name" to (selectedExercise ?: "Exercise"),
                        "durationMinutes" to duration,
                        "caloriesBurned" to calories,
                        "timestamp" to System.currentTimeMillis(),
                        "pointsAwarded" to points
                    )
                    db.collection("exerciseLogs").document(uid).collection("logs").add(log)
                    // update leaderboard (naive client-side write for MVP)
                    val lbRef = db.collection("leaderboards").document("weekly").collection("users").document(uid)
                    lbRef.get().addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            lbRef.update("score", FieldValue.increment(points.toLong()))
                            lbRef.update("caloriesBurned", FieldValue.increment(calories.toLong()))
                        } else {
                            val entry = mapOf("userId" to uid, "displayName" to AuthManager.getEmail().orEmpty(), "score" to points, "streak" to 0, "caloriesBurned" to calories, "weightChange" to 0)
                            lbRef.set(entry)
                        }
                    }
                }) {
                    Text("Log Exercise and Earn Points")
                }
            }
        }
    }
}

@Composable
fun ExerciseCategoryCard(category: ExerciseCategory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = category.color.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(category.icon, contentDescription = null, tint = category.color)
                }
            }

            Column {
                Text(category.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(category.description, color = Color.Gray, fontSize = 14.sp)
            }

            Spacer(Modifier.weight(1f))

            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

data class ExerciseCategory(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)
