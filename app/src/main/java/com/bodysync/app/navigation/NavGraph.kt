package com.bodysync.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bodysync.app.ui.auth.LoginScreen
import com.bodysync.app.ui.auth.RegisterScreen
import com.bodysync.app.ui.screens.splash.SplashScreen
import com.bodysync.app.ui.profile.ProfileSetupScreen
import com.bodysync.app.ui.profile.ProfileScreen
import com.bodysync.app.ui.dashboard.DashboardScreen
import com.bodysync.app.ui.screens.diet.DietScreen
import com.bodysync.app.ui.screens.leaderboard.LeaderboardScreen
import com.bodysync.app.ui.screens.goal.GoalSelectionScreen
import com.bodysync.app.ui.food.FoodScreen
import com.bodysync.app.ui.screens.game.GameLevelsScreen
import com.bodysync.app.ui.screens.chat.ChatScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }

        composable(Routes.LOGIN) {
            LoginScreen(navController, darkMode, onToggleTheme)
        }

        composable(Routes.REGISTER) {
            RegisterScreen(navController, darkMode, onToggleTheme)
        }

        composable(Routes.PROFILE_SETUP) {
            ProfileSetupScreen(navController, darkMode, onToggleTheme)
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController)
        }

        composable(Routes.GOAL) {
            GoalSelectionScreen(navController)
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(navController, darkMode, onToggleTheme)
        }

        composable(Routes.DIET) {
            DietScreen(navController)
        }

        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(navController)
        }

        composable(Routes.FOOD) {
            FoodScreen(navController)
        }

        composable(Routes.GAME_LEVELS) {
            GameLevelsScreen(navController)
        }

        composable(Routes.CHAT) {
            ChatScreen(navController)
        }
    }
}
