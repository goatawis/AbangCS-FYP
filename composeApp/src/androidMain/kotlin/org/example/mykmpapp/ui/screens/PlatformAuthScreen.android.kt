package org.example.mykmpapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.mykmpapp.viewmodel.AuthViewModel

/**
 * Android implementation of PlatformAuthScreen.
 * Uses AuthScreenWrapper to handle Google Sign-In activity results.
 */
@Composable
actual fun PlatformAuthScreen(
    viewModel: AuthViewModel,
    modifier: Modifier
) {
    AuthScreenWrapper(
        viewModel = viewModel,
        modifier = modifier
    )
}
