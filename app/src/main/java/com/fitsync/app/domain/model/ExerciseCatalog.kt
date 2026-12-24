package com.fitsync.app.domain.model

object ExerciseCatalog {
    val starterExercises = listOf(
        Exercise(
            id = "push-up",
            name = "Push-up",
            primaryMuscleGroup = MuscleGroup.CHEST,
            equipment = "Bodyweight",
            guidance = "Press away from the floor with a steady body position.",
        ),
        Exercise(
            id = "dumbbell-bench-press",
            name = "Dumbbell bench press",
            primaryMuscleGroup = MuscleGroup.CHEST,
            equipment = "Dumbbells",
            guidance = "Lower the dumbbells with control, then press upward.",
        ),
        Exercise(
            id = "cable-row",
            name = "Seated cable row",
            primaryMuscleGroup = MuscleGroup.BACK,
            equipment = "Cable machine",
            guidance = "Pull the handles toward your torso, then return slowly.",
        ),
        Exercise(
            id = "lat-pulldown",
            name = "Lat pulldown",
            primaryMuscleGroup = MuscleGroup.BACK,
            equipment = "Cable machine",
            guidance = "Pull the bar toward your upper chest with control.",
        ),
        Exercise(
            id = "shoulder-press",
            name = "Seated dumbbell shoulder press",
            primaryMuscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Dumbbells",
            guidance = "Press the dumbbells overhead, then lower under control.",
        ),
        Exercise(
            id = "lateral-raise",
            name = "Lateral raise",
            primaryMuscleGroup = MuscleGroup.SHOULDERS,
            equipment = "Dumbbells",
            guidance = "Lift your arms outward, then lower them with control.",
        ),
        Exercise(
            id = "biceps-curl",
            name = "Dumbbell biceps curl",
            primaryMuscleGroup = MuscleGroup.ARMS,
            equipment = "Dumbbells",
            guidance = "Bend your elbows to raise the weights, then lower slowly.",
        ),
        Exercise(
            id = "triceps-pressdown",
            name = "Triceps cable pressdown",
            primaryMuscleGroup = MuscleGroup.ARMS,
            equipment = "Cable machine",
            guidance = "Straighten your elbows to press the handle downward.",
        ),
        Exercise(
            id = "goblet-squat",
            name = "Goblet squat",
            primaryMuscleGroup = MuscleGroup.LEGS,
            equipment = "Dumbbell",
            guidance = "Lower into a squat, then stand tall with control.",
        ),
        Exercise(
            id = "romanian-deadlift",
            name = "Romanian deadlift",
            primaryMuscleGroup = MuscleGroup.LEGS,
            equipment = "Dumbbells",
            guidance = "Hinge at the hips, then return to standing with control.",
        ),
        Exercise(
            id = "plank",
            name = "Forearm plank",
            primaryMuscleGroup = MuscleGroup.CORE,
            equipment = "Bodyweight",
            guidance = "Hold a steady forearm-supported position.",
        ),
        Exercise(
            id = "dead-bug",
            name = "Dead bug",
            primaryMuscleGroup = MuscleGroup.CORE,
            equipment = "Bodyweight",
            guidance = "Extend opposite arm and leg in turns while lying on your back.",
        ),
    )

    fun forMuscleGroup(muscleGroup: MuscleGroup): List<Exercise> =
        starterExercises.filter { it.primaryMuscleGroup == muscleGroup }
}
