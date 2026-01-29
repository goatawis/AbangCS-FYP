package org.example.mykmpapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import org.example.mykmpapp.MainActivity
import org.example.mykmpapp.data.repository.auth.AuthRepositoryImpl
import org.example.mykmpapp.di.AppContainer
import org.example.mykmpapp.viewmodel.AuthViewModel

/**
 * Android-specific wrapper for AuthScreen that handles Google Sign-In activity results.
 */
@Composable
fun AuthScreenWrapper(
    viewModel: AuthViewModel = AppContainer.authViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current as MainActivity
    val authRepository = AppContainer.authRepository as AuthRepositoryImpl
    val scope = rememberCoroutineScope()

    // Launcher for Google Sign-In One Tap UI
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        scope.launch {
            val signInResult = authRepository.handleGoogleSignInResult(result.data)
            signInResult.onSuccess {
                viewModel.handleGoogleSignInResult(success = true)
            }.onFailure { error ->
                viewModel.handleGoogleSignInResult(
                    success = false,
                    errorMsg = error.message ?: "Unknown error occurred"
                )
            }
        }
    }

    // Observe when user wants to start Google Sign-In
    LaunchedEffect(viewModel.isGoogleSignInInProgress) {
        if (viewModel.isGoogleSignInInProgress) {
            viewModel.resetGoogleSignInProgress()
            scope.launch {
                val intentResult = authRepository.getGoogleSignInIntent()
                intentResult.onSuccess { intentSenderRequest ->
                    googleSignInLauncher.launch(intentSenderRequest)
                }.onFailure { error ->
                    viewModel.handleGoogleSignInResult(
                        success = false,
                        errorMsg = error.message ?: "Failed to start Google Sign-In"
                    )
                }
            }
        }
    }

    AuthScreen(
        viewModel = viewModel,
        modifier = modifier
    )
}
