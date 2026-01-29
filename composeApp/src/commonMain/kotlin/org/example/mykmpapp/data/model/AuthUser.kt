package org.example.mykmpapp.data.model

/**
 * Represents an authenticated user in the application.
 *
 * @property uid Unique identifier for the user
 * @property email User's email address (null for anonymous users)
 * @property displayName User's display name (null for anonymous users)
 * @property photoUrl URL to user's profile photo (null for anonymous users)
 * @property isAnonymous Whether this is an anonymous/guest user
 */
data class AuthUser(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val isAnonymous: Boolean = false
)
