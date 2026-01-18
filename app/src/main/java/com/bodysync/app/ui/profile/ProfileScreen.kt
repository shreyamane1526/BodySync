package com.bodysync.app.ui.profile

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.navigation.Routes
import com.bodysync.app.firebase.AuthManager
import com.bodysync.app.data.model.UserModel
import com.bodysync.app.ui.components.PrimaryButton
import com.bodysync.app.ui.components.TextInput
import com.bodysync.app.ui.components.BottomNavBar
import com.bodysync.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    var userProfile by remember { mutableStateOf<UserModel?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        AuthManager.getUserProfile { user ->
            userProfile = user
            user?.let {
                name = it.name
                phone = it.phoneNumber
                age = it.age.toString()
                weight = it.weight.toString()
                height = it.height.toString()
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.ExtraBold) },
                actions = {
                    IconButton(onClick = {
                        AuthManager.logout {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.Red)
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(navController, currentRoute = Routes.PROFILE)
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Surface(
                    modifier = Modifier.size(120.dp),
                    shape = CircleShape,
                    color = Primary.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(60.dp), tint = Primary)
                    }
                }

                Text(text = userProfile?.email ?: "", color = Color.Gray, fontSize = 14.sp)
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (isEditing) {
                            Text("Edit Personal Details", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            TextInput(name, "Full Name") { name = it }
                            TextInput(phone, "Phone Number") { phone = it }
                            TextInput(age, "Age") { age = it }
                            
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    TextInput(weight, "Weight (kg)") { weight = it }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    TextInput(height, "Height (cm)") { height = it }
                                }
                            }
                            
                            PrimaryButton("Save Changes", Modifier.fillMaxWidth()) {
                                val updatedUser = userProfile?.copy(
                                    name = name,
                                    phoneNumber = phone,
                                    age = age.toIntOrNull() ?: 0,
                                    weight = weight.toDoubleOrNull() ?: 0.0,
                                    height = height.toDoubleOrNull() ?: 0.0
                                )
                                updatedUser?.let {
                                    AuthManager.saveUserProfile(it) { success ->
                                        if (success) {
                                            userProfile = it
                                            isEditing = false
                                            Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                            
                            TextButton(
                                onClick = { isEditing = false },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Cancel", color = Color.Gray)
                            }
                        } else {
                            ProfileDisplayRow(Icons.Default.Badge, "Name", userProfile?.name ?: "N/A")
                            ProfileDisplayRow(Icons.Default.Phone, "Phone", userProfile?.phoneNumber ?: "N/A")
                            ProfileDisplayRow(Icons.Default.Cake, "Age", userProfile?.age?.toString() ?: "N/A")
                            ProfileDisplayRow(Icons.Default.Flag, "Main Goal", userProfile?.goal ?: "Not Selected")
                            
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                ProfileStatBox(modifier = Modifier.weight(1f), label = "Weight", value = "${userProfile?.weight}kg")
                                ProfileStatBox(modifier = Modifier.weight(1f), label = "Height", value = "${userProfile?.height}cm")
                            }
                            
                            Spacer(Modifier.height(12.dp))
                            
                            OutlinedButton(
                                onClick = { isEditing = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(20.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Primary)
                            ) {
                                Text("Update Profile", color = Primary, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    AuthManager.logout {
                                        navController.navigate(Routes.LOGIN) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFEBEE),
                                    contentColor = Color.Red
                                )
                            ) {
                                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Log Out", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDisplayRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileStatBox(modifier: Modifier, label: String, value: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Primary)
        }
    }
}
