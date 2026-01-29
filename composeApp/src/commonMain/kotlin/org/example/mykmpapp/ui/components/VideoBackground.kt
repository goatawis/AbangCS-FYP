package org.example.mykmpapp.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Common expect declaration for platform-specific video background.
 * Plays the matrix_bg video from resources on supported platforms.
 *
 * @param modifier Modifier for styling
 */
@Composable
expect fun VideoBackground(
    modifier: Modifier = Modifier
)
