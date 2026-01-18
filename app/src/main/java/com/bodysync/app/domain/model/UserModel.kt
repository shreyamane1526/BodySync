package com.bodysync.app.domain.model

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val age: Int = 0,
    val weight: Double = 0.0,
    val goal: String = "",
    val xp: Int = 0,
    val streak: Int = 0
)
