package com.fitsync.app.domain.model

data class UserProfile(
    val uid: String,
    val email: String,
    val displayName: String,
    val dailyProteinTargetGrams: Int,
)
