package com.fitsync.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fitsync.app.R
import com.fitsync.app.feature.auth.AuthScreen
import com.fitsync.app.feature.auth.AuthViewModel
import com.fitsync.app.feature.profile.ProfileScreen
import com.fitsync.app.feature.profile.ProfileViewModel
import com.fitsync.app.domain.model.UserProfile

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val user = authState.user
    var isEditingProfile by remember { mutableStateOf(false) }

    LaunchedEffect(user?.uid) {
        if (user == null) {
            isEditingProfile = false
            profileViewModel.resetForSignedOut()
        }
        else profileViewModel.load(user.uid, user.email)
    }

    when {
        authState.isSessionLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        authState.user == null -> {
            AuthScreen(
                state = authState,
                onEmailChanged = authViewModel::onEmailChanged,
                onPasswordChanged = authViewModel::onPasswordChanged,
                onConfirmationChanged = authViewModel::onConfirmationChanged,
                onSubmit = authViewModel::submit,
                onToggleMode = authViewModel::toggleRegistrationMode,
                onOpenPasswordReset = authViewModel::openPasswordReset,
                onSubmitPasswordReset = authViewModel::submitPasswordReset,
                onBackToSignIn = authViewModel::backToSignIn,
            )
        }
        profileState.isLoading || profileState.profile == null || profileState.error != null ||
            isEditingProfile -> {
            ProfileScreen(
                state = profileState,
                onDisplayNameChanged = profileViewModel::onDisplayNameChanged,
                onProteinTargetChanged = profileViewModel::onProteinTargetChanged,
                onSave = profileViewModel::save,
                onRetry = profileViewModel::retryLoad,
                onClose = { isEditingProfile = false },
                onSignOut = authViewModel::signOut,
            )
        }
        else -> {
            AuthenticatedNavigation(
                profile = requireNotNull(profileState.profile),
                onSignOut = authViewModel::signOut,
                onEditProfile = { isEditingProfile = true },
            )
        }
    }
}

@Composable
private fun AuthenticatedNavigation(
    profile: UserProfile,
    onSignOut: () -> Unit,
    onEditProfile: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {},
                        label = { Text(destination.title) },
                    )
                }
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_greeting, profile.displayName),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(
                            R.string.profile_target_summary,
                            profile.dailyProteinTargetGrams,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Text(
                        text = stringResource(R.string.auth_signed_in_as, profile.email),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = onEditProfile) {
                        Text(stringResource(R.string.profile_open))
                    }
                    TextButton(onClick = onSignOut) {
                        Text(stringResource(R.string.auth_sign_out))
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = AppDestination.HOME.route,
                modifier = Modifier.weight(1f),
            ) {
                AppDestination.entries.forEach { destination ->
                    composable(destination.route) {
                        PlaceholderDestination(title = destination.title)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderDestination(
    title: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "This placeholder will be implemented in a later phase.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
