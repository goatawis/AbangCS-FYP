package org.example.mykmpapp

import org.example.mykmpapp.data.model.Attachment
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File

/**
 * JVM-specific implementation of the [Platform] interface.
 * Provides information about the Java Virtual Machine the application is running on.
 */
class JVMPlatform: Platform {
    /**
     * Pick a file from the device.
     * 
     * @return An [Attachment] representing the selected file, or null if no file was selected.
     */
    override suspend fun pickFile(): Attachment? {
        // TODO: Implement file picking for JVM
        // This would require using AWT/Swing file dialogs or other JVM-specific APIs
        return null
    }
    
    /**
     * Copy text to the system clipboard using AWT Toolkit.
     * 
     * @param text The text to copy to the clipboard.
     */
    override fun copyToClipboard(text: String) {
        val clipboard = Toolkit.getDefaultToolkit().systemClipboard
        val stringSelection = StringSelection(text)
        clipboard.setContents(stringSelection, null)
    }
    
    /**
     * Speak text using system text-to-speech capabilities.
     * Uses platform-specific commands (Windows: SAPI, macOS: say, Linux: espeak/festival).
     * 
     * @param text The text to speak.
     */
    override fun speakText(text: String) {
        try {
            val os = System.getProperty("os.name").lowercase()
            val command = when {
                os.contains("win") -> {
                    // Windows: Use PowerShell with SAPI
                    arrayOf("powershell", "-Command", "Add-Type -AssemblyName System.Speech; (New-Object System.Speech.Synthesis.SpeechSynthesizer).Speak('$text')")
                }
                os.contains("mac") -> {
                    // macOS: Use built-in 'say' command
                    arrayOf("say", text)
                }
                else -> {
                    // Linux: Try espeak first, then festival
                    arrayOf("espeak", text)
                }
            }
            
            ProcessBuilder(*command)
                .redirectErrorStream(true)
                .start()
        } catch (e: Exception) {
            // Fallback: Print to console if TTS fails
            println("TTS not available. Text: $text")
        }
    }
    
    /**
     * Returns the name of the JVM platform including the Java version.
     * @return A string in the format "Java X.Y.Z" where X.Y.Z is the Java version number.
     */
    override fun getPlatformName(): String = "Java ${System.getProperty("java.version")}"
}

/**
 * JVM-specific actual implementation of the [getPlatform] function.
 * @return An instance of [JVMPlatform].
 */
actual fun getPlatform(): Platform = JVMPlatform()
