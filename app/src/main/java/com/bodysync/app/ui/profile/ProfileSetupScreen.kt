package com.bodysync.app.ui.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.bodysync.app.data.model.UserModel
import com.bodysync.app.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    navController: NavHostController,
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var goalWeight by remember { mutableStateOf("") }
    var activityLevel by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val genders = listOf("Male", "Female", "Other")
    val activityLevels = listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active", "Extra Active")

    var genderExpanded by remember { mutableStateOf(false) }
    var activityExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        
        Text(
            text = "Step 1 of 2",
            color = Primary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        
        Spacer(Modifier.height(12.dp))
        
        Text(
            text = "Tell us about you",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )
        
        Text(
            text = "We use this to calculate your BMI and plans",
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            TextInput(name, "Full Name") { name = it }
            TextInput(phone, "Phone Number") { phone = it }
            TextInput(dob, "Date of Birth (DD/MM/YYYY)") { dob = it }

            // Gender Dropdown
            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = !genderExpanded }
            ) {
                OutlinedTextField(
                    value = gender,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gender") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(
                    expanded = genderExpanded,
                    onDismissRequest = { genderExpanded = false }
                ) {
                    genders.forEach { selection ->
                        DropdownMenuItem(
                            text = { Text(selection) },
                            onClick = {
                                gender = selection
                                genderExpanded = false
                            }
                        )
                    }
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    TextInput(weight, "Weight (kg)") { weight = it }
                }
                Box(modifier = Modifier.weight(1f)) {
                    TextInput(goalWeight, "Goal Weight (kg)") { goalWeight = it }
                }
            }

            TextInput(height, "Height (cm)") { height = it }

            // Activity Level Dropdown
            ExposedDropdownMenuBox(
                expanded = activityExpanded,
                onExpandedChange = { activityExpanded = !activityExpanded }
            ) {
                OutlinedTextField(
                    value = activityLevel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Activity Level") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = activityExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(
                    expanded = activityExpanded,
                    onDismissRequest = { activityExpanded = false }
                ) {
                    activityLevels.forEach { selection ->
                        DropdownMenuItem(
                            text = { Text(selection) },
                            onClick = {
                                activityLevel = selection
                                activityExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(48.dp))

        if (isLoading) {
            CircularProgressIndicator(color = Primary)
        } else {
            PrimaryButton(
                text = "Continue",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                if (name.isNotBlank() && phone.isNotBlank() && dob.isNotBlank() && gender.isNotBlank() &&
                    weight.isNotBlank() && height.isNotBlank() && goalWeight.isNotBlank() && activityLevel.isNotBlank()) {
                    isLoading = true
                    val user = UserModel(
                        uid = AuthManager.getUserId() ?: "",
                        name = name,
                        email = AuthManager.getEmail() ?: "",
                        phoneNumber = phone,
                        gender = gender,
                        dateOfBirth = dob,
                        height = height.toDoubleOrNull() ?: 0.0,
                        weight = weight.toDoubleOrNull() ?: 0.0,
                        goalWeight = goalWeight.toDoubleOrNull() ?: 0.0,
                        activityLevel = activityLevel
                    )
                    AuthManager.saveUserProfile(user) { success ->
                        isLoading = false
                        if (success) {
                            navController.navigate(Routes.GOAL)
                        } else {
                            Toast.makeText(context, "Error saving profile", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
    }
}
