package org.example.mykmpapp.data.repository.auth

import kotlinx.coroutines.flow.Flow
import org.example.mykmpapp.data.model.AuthState
import org.example.mykmpapp.data.model.AuthUser

/**
 * Repository interface for authentication operations.
 *
 * This interface defines the contract for authentication-related operations
 * including Google Sign-In, anonymous/guest login, and sign-out functionality.
 */
interface AuthRepository {
    /**
     * Initiates Google Sign-In flow.
     * Platform-specific implementation will handle the OAuth flow.
     *
     * @return Result containing the authenticated user or an error
     */
    suspend fun signInWithGoogle(): Result<AuthUser>

    /**
     * Signs in anonymously (guest mode).
     * Creates a temporary user session without requiring authentication.
     *
     * @return Result containing the anonymous user or an error
     */
    suspend fun signInAnonymously(): Result<AuthUser>

    /**
     * Signs out the current user.
     * Clears all session data and revokes authentication tokens.
     */
    suspend fun signOut()

    /**
     * Gets the currently authenticated user, if any.
     *
     * @return The current user or null if not authenticated
     */
    fun getCurrentUser(): AuthUser?

    /**
     * Observes changes to the authentication state.
     * Emits a new state whenever the user signs in, signs out, or auth state changes.
     *
     * @return Flow of authentication states
     */
    fun observeAuthState(): Flow<AuthState>

    /**
     * Links an anonymous account to a Google account.
     * This allows upgrading a guest user to a permanent Google-authenticated user.
     *
     * @return Result containing the upgraded user or an error
     */
    suspend fun linkAnonymousToGoogle(): Result<AuthUser>

    /**
     * Deletes the current user account.
     * This should only be called for anonymous/guest users.
     *
     * @return Result indicating success or failure of the deletion
     */
    suspend fun deleteCurrentUser(): Result<Unit>
}
