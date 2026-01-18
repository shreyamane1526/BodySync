package com.bodysync.app.ui.food

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.firebase.AuthManager
import com.bodysync.app.navigation.Routes
import com.bodysync.app.ui.components.BottomNavBar
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen(navController: NavHostController) {
    var searchQuery by remember { mutableStateOf("") }
    var foodResult by remember { mutableStateOf<FoodAiResult?>(null) }
    var userGoal by remember { mutableStateOf("Weight Loss") }
    var showAddSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        AuthManager.getUserProfile { user ->
            user?.let { userGoal = it.goal }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("AI Food Analyzer", fontWeight = FontWeight.Bold) }) },
        bottomBar = { BottomNavBar(navController, currentRoute = Routes.FOOD) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search food (e.g., Apple, Chicken, Pizza)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                trailingIcon = {
                    IconButton(onClick = {
                        foodResult = analyzeFood(searchQuery, userGoal)
                    }) {
                        Icon(Icons.Default.Search, contentDescription = null)
                    }
                }
            )

            Spacer(Modifier.height(32.dp))

            foodResult?.let { result ->
                FoodDetailsCard(
                    result = result,
                    onAddToPlan = {
                        val uid = AuthManager.getUserId() ?: return@FoodDetailsCard
                        val date = LocalDate.now().toString()
                        val db = FirebaseFirestore.getInstance()
                        val meal = mapOf(
                            "id" to "meal_added_${System.currentTimeMillis()}",
                            "type" to "Snack",
                            "items" to listOf(
                                mapOf(
                                    "name" to result.name,
                                    "calories" to result.calories,
                                    "protein" to result.protein,
                                    "carbs" to result.carbs,
                                    "fats" to result.fat,
                                    "serving" to 1
                                )
                            ),
                            "totalCalories" to result.calories
                        )
                        val planRef = db.collection("dietPlans").document(uid).collection("days").document(date)
                        planRef.get().addOnSuccessListener { doc ->
                            if (doc.exists()) {
                                planRef.update("meals", FieldValue.arrayUnion(meal))
                                planRef.update("totalCalories", FieldValue.increment(result.calories.toLong()))
                            } else {
                                val plan = mapOf(
                                    "userId" to uid,
                                    "date" to date,
                                    "meals" to listOf(meal),
                                    "totalCalories" to result.calories
                                )
                                planRef.set(plan)
                            }
                            showAddSuccess = true
                        }
                    }
                )
            } ?: Text(
                "Search for food to see if it fits your $userGoal goal.",
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = Color.Gray
            )

            if (showAddSuccess) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Added to today's plan!",
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FoodDetailsCard(result: FoodAiResult, onAddToPlan: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (result.isRecommended) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
        )
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (result.isRecommended) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (result.isRecommended) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (result.isRecommended) "AI Recommended" else "AI Warning",
                    fontWeight = FontWeight.Bold,
                    color = if (result.isRecommended) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(result.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("${result.calories} kcal | P: ${result.protein}g | C: ${result.carbs}g | F: ${result.fat}g", color = Color.Gray)

            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = Color.Black.copy(alpha = 0.1f))

            Text("Recommendation:", fontWeight = FontWeight.Bold)
            Text(result.recommendation, fontSize = 16.sp)

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAddToPlan,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add to today's plan")
            }
        }
    }
}

// Internal AI-like rule engine (No API needed)
fun analyzeFood(name: String, goal: String): FoodAiResult {
    return when (name.lowercase()) {
        "chicken", "chicken breast" -> FoodAiResult(name, 165, 31, 0, 3, true, "Excellent high protein source. Perfect for $goal.")
        "pizza" -> FoodAiResult(name, 266, 11, 33, 10, goal == "Weight Gain", if (goal == "Weight Loss") "High in processed carbs and fats. Avoid for $goal." else "Ok for occasional surplus in $goal.")
        "apple" -> FoodAiResult(name, 52, 0, 14, 0, true, "Great fiber and low calorie. Recommended for all goals.")
        "egg", "eggs" -> FoodAiResult(name, 155, 13, 1, 11, true, "Perfect protein and healthy fat source for $goal.")
        else -> FoodAiResult(name, 0, 0, 0, 0, false, "Analyzing nutrition... (Database update coming soon)")
    }
}

data class FoodAiResult(
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val isRecommended: Boolean,
    val recommendation: String
)
