package com.fitsync.app.domain.model

data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscleGroup: MuscleGroup,
    val equipment: String,
    val guidance: String,
)
