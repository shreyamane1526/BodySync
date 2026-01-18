package com.bodysync.app.ui.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
    import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bodysync.app.navigation.Routes
import com.bodysync.app.ui.components.PrimaryButton
import com.bodysync.app.ui.components.TextInput
import com.bodysync.app.firebase.AuthManager
import com.bodysync.app.ui.theme.Primary

@Composable
fun RegisterScreen(
    navController: NavHostController,
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // top row with theme toggle
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onToggleTheme) {
                Icon(imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode, contentDescription = "Toggle Theme")
            }
        }

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Start your BodySync transformation",
            color = Color.Gray,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 40.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TextInput(value = email, label = "Email Address") { email = it }
            TextInput(value = password, label = "Password (min 6 chars)") { password = it }
        }

        Spacer(Modifier.height(32.dp))

        if (isLoading) {
            CircularProgressIndicator(color = Primary)
        } else {
            PrimaryButton(
                text = "Sign Up",
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                if (email.isNotBlank() && password.length >= 6) {
                    isLoading = true
                    AuthManager.register(email, password) { success, error ->
                        isLoading = false
                        if (success) {
                            navController.navigate(Routes.PROFILE_SETUP)
                        } else {
                            Toast.makeText(context, error ?: "Registration Failed", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Please enter a valid email and 6+ char password", Toast.LENGTH_SHORT).show()
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Already have an account?", color = Color.Gray)
            TextButton(onClick = { navController.navigate(Routes.LOGIN) }) {
                Text("Login", color = Primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
