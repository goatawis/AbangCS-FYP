package org.example.mykmpapp.lifecycle

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import org.example.mykmpapp.data.services.DataCleanupService

/**
 * Observes app lifecycle events to trigger guest user data cleanup.
 *
 * This observer monitors when the app process is stopping and automatically
 * clears all data for guest users. It uses NonCancellable context to ensure
 * cleanup completes even if the app is being killed.
 *
 * @param dataCleanupService Service responsible for data cleanup operations
 * @param coroutineScope Scope for launching cleanup operations
 */
class AppLifecycleObserver(
    private val dataCleanupService: DataCleanupService,
    private val coroutineScope: CoroutineScope
) : DefaultLifecycleObserver {

    companion object {
        private const val TAG = "AppLifecycleObserver"
    }

    /**
     * Called when the app process is stopping.
     * This is our trigger point for guest user data cleanup.
     */
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)

        Log.d(TAG, "App process stopping - checking if cleanup is needed")

        // Use NonCancellable to ensure cleanup completes even if app is killed
        coroutineScope.launch(NonCancellable) {
            try {
                if (dataCleanupService.isCurrentUserGuest()) {
                    Log.i(TAG, "Guest user detected - initiating data cleanup")
                    val result = dataCleanupService.clearGuestUserData()

                    if (result.isSuccess) {
                        Log.i(TAG, "Guest user data cleanup completed successfully")
                    } else {
                        Log.e(TAG, "Guest user data cleanup failed: ${result.exceptionOrNull()?.message}")
                    }
                } else {
                    Log.d(TAG, "Authenticated user - skipping cleanup")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error during cleanup check", e)
            }
        }
    }

    /**
     * Called when the app is coming to the foreground.
     * Can be used for orphaned session detection in the future.
     */
    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        Log.d(TAG, "App process starting")
    }
}
