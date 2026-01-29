package org.example.mykmpapp.data.model

/**
 * Represents the current authentication state of the application.
 */
sealed class AuthState {
    /**
     * Initial state before authentication check is performed
     */
    data object Loading : AuthState()

    /**
     * User is authenticated (either with Google or as guest)
     *
     * @property user The authenticated user details
     */
    data class Authenticated(val user: AuthUser) : AuthState()

    /**
     * User is not authenticated
     */
    data object Unauthenticated : AuthState()

    /**
     * An error occurred during authentication
     *
     * @property message Error message describing what went wrong
     */
    data class Error(val message: String) : AuthState()
}
