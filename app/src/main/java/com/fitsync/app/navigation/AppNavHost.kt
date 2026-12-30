package com.fitsync.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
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
import com.fitsync.app.domain.model.UserProfile
import com.fitsync.app.feature.profile.ProfileScreen
import com.fitsync.app.feature.profile.ProfileViewModel
import com.fitsync.app.feature.nutrition.FoodDiaryScreen
import com.fitsync.app.feature.workoutsession.WorkoutExecutionScreen
import com.fitsync.app.feature.workoutplan.WorkoutPlanScreen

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
                        icon = { DestinationIcon(destination = destination, selected = currentRoute == destination.route) },
                        label = {
                            Text(
                                text = destination.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        },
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
                    .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_greeting, profile.displayName),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.profile_target_summary,
                            profile.dailyProteinTargetGrams,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onEditProfile) {
                    Text(stringResource(R.string.profile_open))
                }
            }

            NavHost(
                navController = navController,
                startDestination = AppDestination.HOME.route,
                modifier = Modifier.weight(1f),
            ) {
                AppDestination.entries.forEach { destination ->
                    composable(destination.route) {
                        if (destination == AppDestination.WORKOUT_PLAN) {
                            WorkoutPlanScreen(uid = profile.uid)
                        } else if (destination == AppDestination.HOME) {
                            WorkoutExecutionScreen(uid = profile.uid)
                        } else if (destination == AppDestination.NUTRITION) {
                            FoodDiaryScreen(
                                uid = profile.uid,
                                dailyProteinTargetGrams = profile.dailyProteinTargetGrams,
                            )
                        } else {
                            PlaceholderDestination(title = destination.title)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationIcon(
    destination: AppDestination,
    selected: Boolean,
) {
    val color = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Canvas(modifier = Modifier.size(24.dp)) {
        scale(
            scaleX = size.width / 24f,
            scaleY = size.height / 24f,
            pivot = Offset.Zero,
        ) {
            val strokeWidth = 2f
            val roundedStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            when (destination) {
                AppDestination.HOME -> {
                    val roof = Path().apply {
                        moveTo(3f, 11f)
                        lineTo(12f, 4f)
                        lineTo(21f, 11f)
                    }
                    drawPath(roof, color, style = roundedStroke)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(6f, 10f),
                        size = Size(12f, 11f),
                        cornerRadius = CornerRadius(2f, 2f),
                        style = roundedStroke,
                    )
                }
                AppDestination.WORKOUT_PLAN -> {
                    drawLine(color, Offset(4f, 12f), Offset(20f, 12f), strokeWidth, cap = StrokeCap.Round)
                    drawRoundRect(color, Offset(2f, 8f), Size(4f, 8f), CornerRadius(1f, 1f))
                    drawRoundRect(color, Offset(7f, 6f), Size(3f, 12f), CornerRadius(1f, 1f))
                    drawRoundRect(color, Offset(14f, 6f), Size(3f, 12f), CornerRadius(1f, 1f))
                    drawRoundRect(color, Offset(18f, 8f), Size(4f, 8f), CornerRadius(1f, 1f))
                }
                AppDestination.NUTRITION -> {
                    val fork = Path().apply {
                        moveTo(5f, 4f)
                        lineTo(5f, 9f)
                        lineTo(11f, 9f)
                        lineTo(11f, 4f)
                        moveTo(8f, 9f)
                        lineTo(8f, 20f)
                    }
                    drawPath(fork, color, style = roundedStroke)
                    drawOval(
                        color = color,
                        topLeft = Offset(15f, 4f),
                        size = Size(5f, 7f),
                        style = roundedStroke,
                    )
                    drawLine(color, Offset(17.5f, 11f), Offset(17.5f, 20f), strokeWidth, cap = StrokeCap.Round)
                }
                AppDestination.FAMILY -> {
                    drawCircle(color, radius = 3f, center = Offset(8f, 8f), style = roundedStroke)
                    drawCircle(color, radius = 3f, center = Offset(16f, 8f), style = roundedStroke)
                    val shoulders = Path().apply {
                        moveTo(2f, 19f)
                        cubicTo(2f, 14f, 5f, 12f, 8f, 12f)
                        cubicTo(11f, 12f, 14f, 14f, 14f, 19f)
                        moveTo(10f, 19f)
                        cubicTo(10f, 14f, 13f, 12f, 16f, 12f)
                        cubicTo(19f, 12f, 22f, 14f, 22f, 19f)
                    }
                    drawPath(shoulders, color, style = roundedStroke)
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
