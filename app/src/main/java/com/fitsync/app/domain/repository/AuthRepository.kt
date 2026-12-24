package com.fitsync.app.domain.repository

import com.fitsync.app.domain.model.AuthActionResult
import com.fitsync.app.domain.model.AuthOperationResult
import com.fitsync.app.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthUser?>

    suspend fun createAccount(email: String, password: String): AuthOperationResult

    suspend fun signIn(email: String, password: String): AuthOperationResult

    suspend fun sendPasswordResetEmail(email: String): AuthActionResult

    fun signOut()
}
