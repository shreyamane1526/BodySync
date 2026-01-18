package com.bodysync.app.ui.screens.diet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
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
import com.bodysync.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietScreen(navController: NavHostController) {
    var userGoal by remember { mutableStateOf("Weight Loss") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        AuthManager.getUserProfile { user ->
            user?.let { userGoal = it.goal }
            isLoading = false
        }
    }

    val dietPlan = when (userGoal) {
        "Weight Gain" -> listOf(
            Meal("Breakfast", "Oatmeal with Peanut Butter & Banana", "600 kcal"),
            Meal("Lunch", "Rice, Beans, and Grilled Chicken", "800 kcal"),
            Meal("Dinner", "Beef Steak with Mashed Potatoes", "750 kcal"),
            Meal("Snack", "Protein Shake & Nuts", "400 kcal")
        )
        "Muscle Gain" -> listOf(
            Meal("Breakfast", "Egg White Omelet & Whole Grain Toast", "450 kcal"),
            Meal("Lunch", "Salmon, Quinoa, and Asparagus", "600 kcal"),
            Meal("Dinner", "Turkey Breast with Sweet Potato", "550 kcal"),
            Meal("Post-Workout", "Whey Protein & Creatine", "200 kcal")
        )
        else -> listOf(
            Meal("Breakfast", "Greek Yogurt with Berries", "250 kcal"),
            Meal("Lunch", "Grilled Chicken Salad", "400 kcal"),
            Meal("Dinner", "Baked Fish with Steamed Veggies", "350 kcal"),
            Meal("Snack", "Green Apple or Almonds", "150 kcal")
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Personalized Diet") }) },
        bottomBar = { BottomNavBar(navController, currentRoute = Routes.DIET) }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Plan for: $userGoal", fontWeight = FontWeight.Bold, color = Primary, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                }
                items(dietPlan) { meal ->
                    MealCard(meal)
                }
            }
        }
    }
}

@Composable
fun MealCard(meal: Meal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Restaurant, contentDescription = null, tint = Primary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(meal.time, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
                Text(meal.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(meal.calories, color = Primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

data class Meal(val time: String, val name: String, val calories: String)
