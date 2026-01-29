package org.example.mykmpapp

import org.example.mykmpapp.data.model.Attachment

/**
 * WebAssembly JavaScript-specific implementation of the [Platform] interface.
 * Provides information about the WebAssembly environment the application is running on.
 */
class WasmPlatform: Platform {
    /**
     * Pick a file from the device.
     * 
     * @return An [Attachment] representing the selected file, or null if no file was selected.
     */
    override suspend fun pickFile(): Attachment? {
        // TODO: Implement file picking for WebAssembly
        // This would require using JavaScript APIs for file picking
        return null
    }
    
    /**
     * Copy text to the system clipboard using the Web Clipboard API.
     * Falls back to a legacy method if the modern API is not available.
     * 
     * @param text The text to copy to the clipboard.
     */
    override fun copyToClipboard(text: String) {
        try {
            // Try to use the modern Clipboard API
            js("navigator.clipboard.writeText(text)")
        } catch (e: Exception) {
            // Fallback for older browsers
            try {
                val textArea = js("document.createElement('textarea')")
                js("textArea.value = text")
                js("document.body.appendChild(textArea)")
                js("textArea.select()")
                js("document.execCommand('copy')")
                js("document.body.removeChild(textArea)")
            } catch (fallbackError: Exception) {
                console.log("Failed to copy to clipboard: $fallbackError")
            }
        }
    }
    
    /**
     * Speak text using the Web Speech API.
     * Falls back to console logging if speech synthesis is not available.
     * 
     * @param text The text to speak.
     */
    override fun speakText(text: String) {
        try {
            // Check if speech synthesis is supported
            js("""
                if ('speechSynthesis' in window) {
                    const utterance = new SpeechSynthesisUtterance(text);
                    utterance.rate = 0.8;
                    utterance.pitch = 1.0;
                    utterance.volume = 1.0;
                    window.speechSynthesis.speak(utterance);
                } else {
                    console.log('Speech synthesis not supported. Text: ' + text);
                }
            """)
        } catch (e: Exception) {
            console.log("Failed to speak text: $e. Text: $text")
        }
    }
    
    /**
     * Returns the name of the WebAssembly platform.
     * @return A string indicating the application is running on the web using Kotlin/Wasm.
     */
    override fun getPlatformName(): String = "Web with Kotlin/Wasm"
}

/**
 * WebAssembly JavaScript-specific actual implementation of the [getPlatform] function.
 * @return An instance of [WasmPlatform].
 */
actual fun getPlatform(): Platform = WasmPlatform()
