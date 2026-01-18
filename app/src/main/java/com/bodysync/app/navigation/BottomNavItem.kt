package com.bodysync.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
) {
    object Dashboard : BottomNavItem("Home", Routes.DASHBOARD, Icons.Default.Home)
    object Food : BottomNavItem("Food", Routes.FOOD, Icons.Default.Restaurant)
    object Game : BottomNavItem("Quest", Routes.GAME_LEVELS, Icons.Default.Gamepad)
    object Exercise : BottomNavItem("Workout", Routes.EXERCISE, Icons.Default.FitnessCenter)
    object Profile : BottomNavItem("Profile", Routes.PROFILE, Icons.Default.Person)
}
