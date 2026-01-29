package org.example.mykmpapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.example.mykmpapp.data.ai.AIConfig
import org.example.mykmpapp.data.model.AuthState
import org.example.mykmpapp.di.AppContainer
import org.example.mykmpapp.ui.screens.PlatformAuthScreen
import org.example.mykmpapp.ui.screens.ChatScreen
import org.example.mykmpapp.ui.theme.MyKMPApp2025Theme
import org.example.mykmpapp.viewmodel.ChatViewModel

/**
 * Function to set the Google Gemini API key.
 * 
 * @param apiKey The API key for Google Gemini.
 */
fun setGeminiApiKey(apiKey: String) {
    AIConfig.GEMINI_API_KEY = apiKey
}

/**
 * Function to set the DeepSeek API key.
 *
 * @param apiKey The API key for DeepSeek.
 */
fun setDeepseekApiKey(apiKey: String) {
    AIConfig.DEEPSEEK_API_KEY = apiKey
}

/**
 * The main composable function that serves as the entry point for the application UI.
 * 
 * This function manages the authentication flow - showing the login screen first,
 * then the chat screen after successful authentication. It initializes both the
 * [AuthViewModel] and [ChatViewModel] and manages the navigation between screens.
 * 
 * To use this application with AI models, you need to set the API keys for both
 * Google Gemini and DeepSeek:
 * 
 * ```kotlin
 * setGeminiApiKey("YOUR_GOOGLE_GEMINI_API_KEY_HERE")
 * setDeepseekApiKey("YOUR_DEEPSEEK_API_KEY_HERE")
 * ```
 * 
 * The UI is wrapped in a Surface that fills the entire screen and uses the background
 * color from the MaterialTheme's color scheme.
 */
@Composable
@Preview
fun App() {
    // Get ViewModels from AppContainer (initialized in MainActivity)
    val authViewModel = remember { AppContainer.authViewModel }
    val chatViewModel = remember { ChatViewModel() }

    // Note: API keys are now initialized in platform-specific code (MainActivity for Android)
    // to use secure BuildConfig values instead of hardcoded strings

    // Observe authentication state
    val authState by authViewModel.authState.collectAsState()

    MyKMPApp2025Theme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (authState) {
                is AuthState.Loading -> {
                    // Show loading indicator while checking auth state
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is AuthState.Authenticated -> {
                    // User is signed in, show main chat screen
                    ChatScreen(
                        viewModel = chatViewModel,
                        onLogout = authViewModel::signOut
                    )
                }
                is AuthState.Unauthenticated, is AuthState.Error -> {
                    // User is not signed in or there was an error, show auth screen
                    PlatformAuthScreen(viewModel = authViewModel)
                }
            }
        }
    }
}
