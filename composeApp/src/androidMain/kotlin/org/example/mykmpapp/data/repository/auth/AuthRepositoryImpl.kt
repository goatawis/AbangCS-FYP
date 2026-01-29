package org.example.mykmpapp.data.repository.auth

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import org.example.mykmpapp.data.model.AuthState
import org.example.mykmpapp.data.model.AuthUser

/**
 * Android implementation of [AuthRepository] using Firebase Authentication.
 *
 * @property auth Firebase Authentication instance
 * @property activity Activity context needed for Google Sign-In flow
 * @property webClientId OAuth 2.0 web client ID from Firebase Console
 */
class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val activity: Activity,
    private val webClientId: String
) : AuthRepository {

    private val oneTapClient: SignInClient = Identity.getSignInClient(activity)

    /**
     * Converts a Firebase User to our app's AuthUser model.
     */
    private fun FirebaseUser.toAuthUser(): AuthUser {
        return AuthUser(
            uid = uid,
            email = email,
            displayName = displayName,
            photoUrl = photoUrl?.toString(),
            isAnonymous = isAnonymous
        )
    }

    /**
     * Initiates Google Sign-In using One Tap UI.
     * Returns a PendingIntent that should be launched via ActivityResultLauncher.
     */
    suspend fun getGoogleSignInIntent(): Result<IntentSenderRequest> {
        return try {
            val signInRequest = BeginSignInRequest.builder()
                .setGoogleIdTokenRequestOptions(
                    BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                        .setSupported(true)
                        .setServerClientId(webClientId)
                        .setFilterByAuthorizedAccounts(false) // Show all Google accounts
                        .build()
                )
                .setAutoSelectEnabled(false) // Don't auto-select account
                .build()

            val result = oneTapClient.beginSignIn(signInRequest).await()
            val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent).build()
            Result.success(intentSenderRequest)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Handles the result from Google Sign-In activity.
     * Exchanges the Google ID token for Firebase auth credentials.
     */
    suspend fun handleGoogleSignInResult(data: android.content.Intent?): Result<AuthUser> {
        return try {
            val credential = oneTapClient.getSignInCredentialFromIntent(data)
            val googleIdToken = credential.googleIdToken

            if (googleIdToken != null) {
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = auth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user

                if (user != null) {
                    Result.success(user.toAuthUser())
                } else {
                    Result.failure(Exception("Sign in successful but user is null"))
                }
            } else {
                Result.failure(Exception("Google ID token is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(): Result<AuthUser> {
        // This method is not directly used. Instead, we use getGoogleSignInIntent
        // and handleGoogleSignInResult due to the async nature of Google Sign-In
        return Result.failure(Exception("Use getGoogleSignInIntent instead"))
    }

    override suspend fun signInAnonymously(): Result<AuthUser> {
        return try {
            val authResult = auth.signInAnonymously().await()
            val user = authResult.user

            if (user != null) {
                Result.success(user.toAuthUser())
            } else {
                Result.failure(Exception("Anonymous sign in successful but user is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        try {
            // Sign out from Firebase
            auth.signOut()
            // Sign out from Google One Tap
            oneTapClient.signOut().await()
        } catch (e: Exception) {
            // Log error but don't throw - sign out should always succeed
            e.printStackTrace()
        }
    }

    override fun getCurrentUser(): AuthUser? {
        return auth.currentUser?.toAuthUser()
    }

    override fun observeAuthState(): Flow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                trySend(AuthState.Authenticated(user.toAuthUser()))
            } else {
                trySend(AuthState.Unauthenticated)
            }
        }

        auth.addAuthStateListener(listener)

        // Emit current state immediately
        val currentUser = auth.currentUser
        if (currentUser != null) {
            trySend(AuthState.Authenticated(currentUser.toAuthUser()))
        } else {
            trySend(AuthState.Unauthenticated)
        }

        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    override suspend fun linkAnonymousToGoogle(): Result<AuthUser> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser == null || !currentUser.isAnonymous) {
                return Result.failure(Exception("No anonymous user to link"))
            }

            // This would require getting the Google credential first
            // For now, return failure - this can be implemented later if needed
            Result.failure(Exception("Link anonymous account not yet implemented"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Links an anonymous account to a Google account using provided credential.
     * This method should be called after obtaining Google Sign-In credentials.
     * After successful linking, the DataCleanupService should be called to clear guest data.
     */
    suspend fun linkAnonymousAccountWithCredential(data: android.content.Intent?): Result<AuthUser> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser == null || !currentUser.isAnonymous) {
                return Result.failure(Exception("No anonymous user to link"))
            }

            val credential = oneTapClient.getSignInCredentialFromIntent(data)
            val googleIdToken = credential.googleIdToken

            if (googleIdToken != null) {
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                val authResult = currentUser.linkWithCredential(firebaseCredential).await()
                val user = authResult.user

                if (user != null) {
                    // Note: After this succeeds, the caller should invoke
                    // DataCleanupService.clearGuestUserData() to clear the old guest data
                    Result.success(user.toAuthUser())
                } else {
                    Result.failure(Exception("Account linking successful but user is null"))
                }
            } else {
                Result.failure(Exception("Google ID token is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCurrentUser(): Result<Unit> {
        return try {
            val user = auth.currentUser
            if (user == null) {
                return Result.failure(Exception("No user to delete"))
            }

            if (!user.isAnonymous) {
                return Result.failure(Exception("Cannot delete non-guest user"))
            }

            user.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
