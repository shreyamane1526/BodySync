package com.bodysync.app.data.model

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val gender: String = "",
    val dateOfBirth: String = "",
    val age: Int = 0,
    val height: Double = 0.0,
    val weight: Double = 0.0,
    val goalWeight: Double = 0.0,
    val activityLevel: String = "",
    val goal: String = "", // Weight Loss, Weight Gain, Muscle Gain
    val friends: List<String> = emptyList(),
    val currentXp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val points: Int = 0,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
