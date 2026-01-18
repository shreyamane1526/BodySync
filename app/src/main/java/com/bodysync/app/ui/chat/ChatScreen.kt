package com.bodysync.app.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun ChatScreenOld(nav: NavHostController) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Old Chat")
    }
}
