package org.example.mykmpapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Expect function for Complaint screen
 * Actual implementation is platform-specific
 */
@Composable
expect fun ComplaintScreenWrapper(
    showList: Boolean,
    onNavigateBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onViewComplaints: () -> Unit,
    onBackToSubmission: () -> Unit,
    modifier: Modifier = Modifier
)
