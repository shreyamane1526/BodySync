package com.bodysync.app.ui.friends

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.bodysync.app.navigation.Routes
import com.bodysync.app.ui.components.BottomNavBar
import com.bodysync.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(navController: NavHostController) {
    var searchQuery by remember { mutableStateOf("") }
    
    val friendsList = listOf(
        Friend("Alex Rivera", "Muscle Gain", "Level 4", true),
        Friend("Sarah Chen", "Weight Loss", "Level 2", false),
        Friend("Mike Johnson", "Weight Gain", "Level 3", true)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Collaborate") }) },
        bottomBar = { BottomNavBar(navController, currentRoute = Routes.FRIENDS) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Find friends by phone or email") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )

            Spacer(Modifier.height(32.dp))

            Text("Your Squad", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(friendsList) { friend ->
                    FriendCard(friend)
                }
            }
        }
    }
}

@Composable
fun FriendCard(friend: Friend) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = Primary.copy(alpha = 0.1f)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Primary)
                }
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(friend.name, fontWeight = FontWeight.Bold)
                Text("${friend.goal} • ${friend.level}", color = Color.Gray, fontSize = 12.sp)
            }

            if (friend.isOnline) {
                Box(modifier = Modifier.size(10.dp).background(Color.Green, CircleShape))
            }

            IconButton(onClick = { /* Navigate to Chat */ }) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Primary)
            }
        }
    }
}

data class Friend(val name: String, val goal: String, val level: String, val isOnline: Boolean)
