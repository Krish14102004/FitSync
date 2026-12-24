package com.fitsync.app.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    @Test
    fun filtersStarterExercisesBySelectedMuscleGroup() {
        val exercises = ExerciseCatalog.forMuscleGroup(MuscleGroup.CHEST)

        assertFalse(exercises.isEmpty())
        assertTrue(exercises.all { it.primaryMuscleGroup == MuscleGroup.CHEST })
    }

    @Test
    fun restFocusHasNoExercises() {
        assertTrue(ExerciseCatalog.forMuscleGroup(MuscleGroup.REST).isEmpty())
    }
}
