package org.example.mykmpapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.mykmpapp.viewmodel.AuthViewModel

/**
 * Platform-specific composable for the authentication screen.
 * On Android, this will use AuthScreenWrapper to handle Google Sign-In activity results.
 */
@Composable
expect fun PlatformAuthScreen(
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier
)
