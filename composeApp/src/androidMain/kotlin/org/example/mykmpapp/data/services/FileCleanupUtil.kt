package org.example.mykmpapp.data.services

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Utility class for cleaning up attachment files from local storage.
 *
 * This class handles the deletion of message attachment files stored in
 * the app's files directory.
 *
 * @param context Android application context for accessing the files directory
 */
class FileCleanupUtil(private val context: Context) {

    companion object {
        private const val TAG = "FileCleanupUtil"
    }

    /**
     * Deletes all attachment files from disk.
     *
     * This method iterates through the provided file paths and attempts to delete
     * each file. If a file doesn't exist or cannot be deleted, the error is logged
     * but the operation continues for remaining files.
     *
     * @param paths List of file paths to delete
     */
    suspend fun deleteAllAttachments(paths: List<String>) = withContext(Dispatchers.IO) {
        var successCount = 0
        var errorCount = 0

        paths.forEach { path ->
            try {
                val file = File(path)
                if (file.exists()) {
                    if (file.delete()) {
                        successCount++
                        Log.d(TAG, "Deleted attachment: $path")
                    } else {
                        errorCount++
                        Log.w(TAG, "Failed to delete attachment: $path")
                    }
                } else {
                    Log.d(TAG, "Attachment file not found (may already be deleted): $path")
                }
            } catch (e: Exception) {
                errorCount++
                Log.e(TAG, "Error deleting attachment: $path", e)
            }
        }

        Log.i(TAG, "Attachment cleanup completed: $successCount deleted, $errorCount errors")
    }

    /**
     * Deletes a specific attachment file from disk.
     *
     * @param path File path to delete
     * @return true if the file was successfully deleted, false otherwise
     */
    suspend fun deleteAttachment(path: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(path)
            if (file.exists()) {
                val deleted = file.delete()
                if (deleted) {
                    Log.d(TAG, "Deleted attachment: $path")
                } else {
                    Log.w(TAG, "Failed to delete attachment: $path")
                }
                return@withContext deleted
            } else {
                Log.d(TAG, "Attachment file not found: $path")
                return@withContext false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting attachment: $path", e)
            return@withContext false
        }
    }
}
