package com.bodysync.app.navigation

import androidx.navigation.NavHostController

fun NavHostController.go(route: String) {
    navigate(route)
}

fun NavHostController.goAndClear(route: String) {
    navigate(route) {
        popUpTo(0)
    }
}
