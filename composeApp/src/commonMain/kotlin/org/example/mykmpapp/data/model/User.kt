package org.example.mykmpapp.data.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Data class representing a user in the chat application.
 * 
 * Users can be human users, AI assistants, or system entities.
 * Each user has a unique identifier, display name, and visual properties
 * for UI representation.
 * 
 * This class is marked as [Immutable] to optimize Compose recompositions.
 */
@Immutable
data class User(
    /**
     * Unique identifier for the user.
     */
    val id: String,

    /**
     * Display name of the user shown in the UI.
     */
    val name: String,

    /**
     * Optional URL to the user's avatar image.
     * If null, the UI should display a fallback avatar based on the profile color.
     */
    val avatarUrl: String? = null,

    /**
     * Color used for the user's profile in the UI.
     * Used for avatar backgrounds, message bubbles, etc.
     */
    val profileColor: Color = Color.Gray,

    /**
     * Flag indicating whether this user is an AI entity.
     * AI users may have different UI treatments or capabilities.
     */
    val isAi: Boolean = false
) {
    companion object {
        /**
         * Predefined user representing the current human user of the application.
         * Uses a blue profile color for visual identification.
         */
        val CURRENT_USER = User(
            id = "user",
            name = "You",
            profileColor = Color(0xFF1976D2) // Blue
        )

        /**
         * Predefined user representing the AI assistant.
         * Uses a green profile color and is marked as an AI entity.
         */
        val AI_ASSISTANT = User(
            id = "assistant",
            name = "AbangCS",
            profileColor = Color(0xFF43A047), // Green
            isAi = true
        )

        /**
         * Predefined user representing system messages.
         * Uses a red profile color for visual distinction of system notifications.
         */
        val SYSTEM = User(
            id = "system",
            name = "System",
            profileColor = Color(0xFFE53935) // Red
        )
    }
}
