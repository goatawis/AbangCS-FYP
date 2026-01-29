package org.example.mykmpapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.russhwolf.settings.Settings
import org.example.mykmpapp.di.MarketIntelligenceContainer

/**
 * Android implementation of Complaint screen wrapper
 * Shows submission or list screen based on showList parameter
 */
@Composable
actual fun ComplaintScreenWrapper(
    showList: Boolean,
    onNavigateBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onViewComplaints: () -> Unit,
    onBackToSubmission: () -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    var isReady by remember { mutableStateOf(false) }
    var hasApiKey by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Check if LLM is configured (Hugging Face)
        val settings = Settings()
        val huggingFaceToken = settings.getStringOrNull("hugging_face_token")

        val isConfigured = !huggingFaceToken.isNullOrBlank()

        if (isConfigured) {
            hasApiKey = true

            // Initialize container if not already initialized
            if (!MarketIntelligenceContainer.isInitialized) {
                val userId = settings.getStringOrNull("current_user_id") ?: "default"
                MarketIntelligenceContainer.initialize(
                    context = context,
                    geminiApiKey = "",
                    userId = userId
                )
            }
        }

        isReady = true
    }

    if (!isReady) {
        // Show loading while checking initialization
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // Empty loading state
        }
    } else if (hasApiKey && MarketIntelligenceContainer.isInitialized) {
        // Show appropriate complaint screen
        if (showList) {
            ComplaintListScreen(
                viewModel = MarketIntelligenceContainer.complaintViewModel,
                onNavigateBack = onBackToSubmission,
                modifier = modifier
            )
        } else {
            ComplaintSubmissionScreen(
                viewModel = MarketIntelligenceContainer.complaintViewModel,
                onNavigateBack = onNavigateBack,
                onViewComplaints = onViewComplaints,
                modifier = modifier
            )
        }
    } else {
        // Show placeholder - API key not configured
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Customer Complaints",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Configure your Hugging Face API token in Settings to enable AI-powered complaint categorization",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                TextButton(onClick = {
                    onNavigateBack()
                    onOpenSettings()
                }) {
                    Text("Go to Settings")
                }
            }
        }
    }
}
