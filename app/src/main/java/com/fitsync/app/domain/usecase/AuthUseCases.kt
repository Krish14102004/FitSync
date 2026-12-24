package com.fitsync.app.domain.usecase

import com.fitsync.app.domain.model.AuthOperationResult
import com.fitsync.app.domain.model.AuthActionResult
import com.fitsync.app.domain.model.AuthUser
import com.fitsync.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthState @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<AuthUser?> = authRepository.authState
}

class CreateAccount @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AuthOperationResult =
        authRepository.createAccount(email, password)
}

class SignIn @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AuthOperationResult =
        authRepository.signIn(email, password)
}

class SendPasswordResetEmail @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String): AuthActionResult =
        authRepository.sendPasswordResetEmail(email)
}

class SignOut @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke() = authRepository.signOut()
}
