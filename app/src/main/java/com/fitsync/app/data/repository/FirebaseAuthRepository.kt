package com.fitsync.app.data.repository

import com.fitsync.app.data.remote.firebase.FirebaseAuthDataSource
import com.fitsync.app.domain.model.AuthFailure
import com.fitsync.app.domain.model.AuthActionResult
import com.fitsync.app.domain.model.AuthOperationResult
import com.fitsync.app.domain.model.AuthUser
import com.fitsync.app.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource,
) : AuthRepository {
    override val authState: Flow<AuthUser?> = authDataSource.authState
        .map { user -> user?.toAuthUser() }
        .distinctUntilChanged()

    override suspend fun createAccount(
        email: String,
        password: String,
    ): AuthOperationResult = performAuthOperation {
        authDataSource.createAccount(email, password)
    }

    override suspend fun signIn(
        email: String,
        password: String,
    ): AuthOperationResult = performAuthOperation {
        authDataSource.signIn(email, password)
    }

    override suspend fun sendPasswordResetEmail(email: String): AuthActionResult =
        try {
            authDataSource.sendPasswordResetEmail(email)
            AuthActionResult.Success
        } catch (exception: FirebaseNetworkException) {
            AuthActionResult.Failure(AuthFailure.NETWORK)
        } catch (exception: FirebaseAuthException) {
            if (exception.errorCode == "ERROR_USER_NOT_FOUND" ||
                exception.errorCode == "ERROR_USER_DISABLED"
            ) {
                AuthActionResult.Success
            } else {
                AuthActionResult.Failure(exception.toAuthFailure())
            }
        }

    override fun signOut() {
        authDataSource.signOut()
    }

    private suspend fun performAuthOperation(
        operation: suspend () -> FirebaseUser?,
    ): AuthOperationResult {
        return try {
            val user = operation()
            if (user == null) {
                AuthOperationResult.Failure(AuthFailure.UNKNOWN)
            } else {
                AuthOperationResult.Success(user.toAuthUser())
            }
        } catch (exception: FirebaseNetworkException) {
            AuthOperationResult.Failure(AuthFailure.NETWORK)
        } catch (exception: FirebaseAuthException) {
            AuthOperationResult.Failure(exception.toAuthFailure())
        }
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(
        uid = uid,
        email = email,
    )

    private fun FirebaseAuthException.toAuthFailure(): AuthFailure =
        when (errorCode) {
            "ERROR_INVALID_EMAIL" -> AuthFailure.INVALID_EMAIL
            "ERROR_EMAIL_ALREADY_IN_USE" -> AuthFailure.EMAIL_ALREADY_EXISTS
            "ERROR_WEAK_PASSWORD" -> AuthFailure.WEAK_PASSWORD
            "ERROR_INVALID_CREDENTIAL",
            "ERROR_INVALID_LOGIN_CREDENTIAL",
            "ERROR_USER_NOT_FOUND",
            "ERROR_WRONG_PASSWORD",
            -> AuthFailure.INVALID_CREDENTIALS
            "ERROR_USER_DISABLED" -> AuthFailure.USER_DISABLED
            "ERROR_NETWORK_REQUEST_FAILED" -> AuthFailure.NETWORK
            else -> AuthFailure.UNKNOWN
        }
}
