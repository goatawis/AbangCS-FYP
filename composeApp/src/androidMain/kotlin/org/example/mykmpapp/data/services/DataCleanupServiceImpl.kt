package org.example.mykmpapp.data.services

import android.util.Log
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.example.mykmpapp.data.database.DatabaseManager
import org.example.mykmpapp.data.repository.LlmPreferencesRepository
import org.example.mykmpapp.data.repository.auth.AuthRepository

/**
 * Android implementation of DataCleanupService.
 *
 * This service orchestrates the cleanup of all guest user data, including:
 * - SQLDelight database tables
 * - File attachments
 * - LLM preferences
 * - Firebase anonymous authentication session
 *
 * @param authRepository Repository for authentication operations
 * @param databaseManager Manager for database operations
 * @param llmPreferencesRepository Repository for LLM preferences
 * @param fileCleanupUtil Utility for file deletion operations
 */
class DataCleanupServiceImpl(
    private val authRepository: AuthRepository,
    private val databaseManager: DatabaseManager,
    private val llmPreferencesRepository: LlmPreferencesRepository,
    private val fileCleanupUtil: FileCleanupUtil
) : DataCleanupService {

    companion object {
        private const val TAG = "DataCleanupService"
    }

    override suspend fun isCurrentUserGuest(): Boolean {
        return authRepository.getCurrentUser()?.isAnonymous ?: false
    }

    override suspend fun clearGuestUserData(): Result<Unit> = withContext(NonCancellable) {
        try {
            // Verify user is guest before proceeding
            if (!isCurrentUserGuest()) {
                Log.w(TAG, "Attempted to clear data for non-guest user. Aborting.")
                return@withContext Result.failure(
                    IllegalStateException("Cannot clear data for authenticated user")
                )
            }

            Log.i(TAG, "Starting guest user data cleanup...")

            // Step 1: Get attachment paths before deleting database records
            val attachmentPaths = try {
                databaseManager.getAllAttachmentPaths()
            } catch (e: Exception) {
                Log.e(TAG, "Error retrieving attachment paths", e)
                emptyList()
            }

            // Step 2: Clear all database tables
            try {
                databaseManager.clearAllTables()
                Log.i(TAG, "Database tables cleared successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error clearing database tables", e)
                // Continue with other cleanup operations even if this fails
            }

            // Step 3: Delete attachment files from disk
            if (attachmentPaths.isNotEmpty()) {
                try {
                    fileCleanupUtil.deleteAllAttachments(attachmentPaths)
                    Log.i(TAG, "Attachment files cleanup completed")
                } catch (e: Exception) {
                    Log.e(TAG, "Error deleting attachment files", e)
                    // Continue with other cleanup operations even if this fails
                }
            }

            // Step 4: Clear LLM preferences
            try {
                llmPreferencesRepository.clearPreferences()
                Log.i(TAG, "LLM preferences cleared successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error clearing LLM preferences", e)
                // Continue with other cleanup operations even if this fails
            }

            // Step 5: Delete Firebase anonymous user
            try {
                authRepository.deleteCurrentUser()
                Log.i(TAG, "Firebase anonymous user deleted successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting Firebase user", e)
                // This is acceptable - user may already be deleted or session expired
            }

            Log.i(TAG, "Guest user data cleanup completed successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during cleanup", e)
            Result.failure(e)
        }
    }
}
