package com.fitsync.app.feature.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileInputValidatorTest {
    @Test
    fun rejectsBlankDisplayName() {
        assertEquals(
            ProfileInputError.NAME_REQUIRED,
            ProfileInputValidator.validate("   ", "120"),
        )
    }

    @Test
    fun rejectsProteinTargetsOutsideSupportedRange() {
        assertEquals(
            ProfileInputError.INVALID_PROTEIN_TARGET,
            ProfileInputValidator.validate("Alex", "501"),
        )
    }

    @Test
    fun acceptsTrimmedNameAndValidProteinTarget() {
        assertNull(ProfileInputValidator.validate(" Alex ", "120"))
    }
}
