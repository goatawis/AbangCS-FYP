package org.example.mykmpapp

import org.example.mykmpapp.data.model.Attachment

/**
 * Interface for platform-specific functionality.
 */
interface Platform {
    /**
     * Pick a file from the device.
     * 
     * @return An [Attachment] representing the selected file, or null if no file was selected.
     */
    suspend fun pickFile(): Attachment?
    
    /**
     * Copy text to the system clipboard.
     * 
     * @param text The text to copy to the clipboard.
     */
    fun copyToClipboard(text: String)
    
    /**
     * Speak the given text using text-to-speech.
     * 
     * @param text The text to speak.
     */
    fun speakText(text: String)
    
    /**
     * Get the name of the platform.
     * 
     * @return The platform name (e.g., "Android", "iOS", "JVM", "Web").
     */
    fun getPlatformName(): String
}

/**
 * Expect declaration for the platform-specific implementation.
 */
expect fun getPlatform(): Platform