package org.example.mykmpapp.data.model

/**
 * Enum representing available LLM providers for the chat feature.
 */
enum class LlmProvider(val displayName: String, val requiresApiKey: Boolean) {
    /**
     * OpenRouter - Default provider, uses the app's built-in API key.
     */
    OPENROUTER("OpenRouter", false),

    /**
     * Hugging Face - Alternative provider, requires user's own API token.
     */
    HUGGING_FACE("Hugging Face", true);

    companion object {
        /**
         * Get provider by name, defaulting to OPENROUTER if not found.
         */
        fun fromName(name: String): LlmProvider {
            return entries.find { it.name == name } ?: OPENROUTER
        }
    }
}
