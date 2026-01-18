package com.bodysync.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.bodysync.app.navigation.AppNavGraph
import com.bodysync.app.ui.theme.BodySyncTheme

@Composable
fun BodySyncApp() {
    val navController = rememberNavController()
    var darkMode by remember { mutableStateOf(false) } // Default or logic for system theme

    BodySyncTheme(darkTheme = darkMode) {
        AppNavGraph(
            navController = navController,
            darkMode = darkMode,
            onToggleTheme = { darkMode = !darkMode }
        )
    }
}
