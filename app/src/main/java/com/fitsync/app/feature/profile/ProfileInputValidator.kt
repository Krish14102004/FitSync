package com.fitsync.app.feature.profile

object ProfileInputValidator {
    fun validate(displayName: String, proteinTarget: String): ProfileInputError? {
        if (displayName.trim().isEmpty()) return ProfileInputError.NAME_REQUIRED
        if (displayName.trim().length > MAX_NAME_LENGTH) return ProfileInputError.NAME_TOO_LONG

        val target = proteinTarget.toIntOrNull()
        if (target == null) return ProfileInputError.INVALID_PROTEIN_TARGET
        if (target !in MIN_PROTEIN_TARGET..MAX_PROTEIN_TARGET) {
            return ProfileInputError.INVALID_PROTEIN_TARGET
        }
        return null
    }

    const val MIN_PROTEIN_TARGET = 1
    const val MAX_PROTEIN_TARGET = 500
    const val MAX_NAME_LENGTH = 80
}

enum class ProfileInputError {
    NAME_REQUIRED,
    NAME_TOO_LONG,
    INVALID_PROTEIN_TARGET,
}
