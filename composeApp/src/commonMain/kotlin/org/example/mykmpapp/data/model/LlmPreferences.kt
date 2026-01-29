package org.example.mykmpapp.data.model

/**
 * Data class representing user's LLM provider preferences.
 */
data class LlmPreferences(
    /**
     * The selected LLM provider.
     */
    val provider: LlmProvider = LlmProvider.OPENROUTER,

    /**
     * Hugging Face API token (required when using Hugging Face provider).
     */
    val huggingFaceToken: String = "",

    /**
     * Hugging Face model ID to use.
     */
    val huggingFaceModel: String = DEFAULT_HUGGING_FACE_MODEL
) {
    /**
     * Check if the current configuration is valid for use.
     */
    val isValid: Boolean
        get() = when (provider) {
            LlmProvider.OPENROUTER -> true // OpenRouter uses built-in key
            LlmProvider.HUGGING_FACE -> huggingFaceToken.isNotBlank()
        }

    /**
     * Get validation error message if configuration is invalid.
     */
    val validationError: String?
        get() = when {
            provider == LlmProvider.HUGGING_FACE && huggingFaceToken.isBlank() ->
                "Hugging Face API token is required"
            else -> null
        }

    companion object {
        const val DEFAULT_HUGGING_FACE_MODEL = "ragib01/Qwen3-4B-customer-support"
    }
}
