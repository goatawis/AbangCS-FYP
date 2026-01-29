package org.example.mykmpapp.data.services

/**
 * Service for managing ephemeral guest user data lifecycle.
 *
 * This service handles the cleanup of all data associated with guest users
 * when the app process is killed or when they upgrade to authenticated accounts.
 */
interface DataCleanupService {
    /**
     * Clears all data for the current guest user, including:
     * - All database tables (conversations, messages, orders, etc.)
     * - File attachments from local storage
     * - LLM preferences and settings
     * - Firebase anonymous authentication session
     *
     * This method is safe to call - it will only perform cleanup if the current
     * user is an anonymous/guest user.
     *
     * @return Result indicating success or failure of the cleanup operation
     */
    suspend fun clearGuestUserData(): Result<Unit>

    /**
     * Checks if the current user is a guest user (anonymous).
     *
     * @return true if the current user is anonymous/guest, false otherwise
     */
    suspend fun isCurrentUserGuest(): Boolean
}
