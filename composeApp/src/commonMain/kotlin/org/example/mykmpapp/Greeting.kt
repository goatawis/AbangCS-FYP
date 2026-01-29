package org.example.mykmpapp

/**
 * A class that provides greeting functionality for the application.
 * Uses the platform-specific implementation to customize the greeting message.
 */
class Greeting {
    /**
     * The platform instance obtained from the platform-specific implementation.
     */
    private val platform = getPlatform()

    /**
     * Generates a greeting message that includes the platform name.
     * 
     * @return A string containing a greeting message with the platform name.
     */
    fun greet(): String {
        return "Hello, ${platform.getPlatformName()}!"
    }
}
