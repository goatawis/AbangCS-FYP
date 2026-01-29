package org.example.mykmpapp.data.repository

import com.russhwolf.settings.Settings
import org.example.mykmpapp.data.model.LlmPreferences
import org.example.mykmpapp.data.model.LlmProvider

/**
 * Repository for managing LLM provider preferences.
 * Uses multiplatform-settings library for persistent storage.
 */
class LlmPreferencesRepository(
    private val settings: Settings = Settings()
) {
    companion object {
        private const val KEY_PROVIDER = "llm_provider"
        private const val KEY_HUGGING_FACE_TOKEN = "hugging_face_token"
        private const val KEY_HUGGING_FACE_MODEL = "hugging_face_model"
    }

    /**
     * Load saved LLM preferences.
     * @return LlmPreferences with saved values or defaults.
     */
    fun loadPreferences(): LlmPreferences {
        val providerName = settings.getStringOrNull(KEY_PROVIDER) ?: LlmProvider.OPENROUTER.name
        val provider = LlmProvider.fromName(providerName)
        val huggingFaceToken = settings.getStringOrNull(KEY_HUGGING_FACE_TOKEN) ?: ""
        val huggingFaceModel = settings.getStringOrNull(KEY_HUGGING_FACE_MODEL)
            ?: LlmPreferences.DEFAULT_HUGGING_FACE_MODEL

        return LlmPreferences(
            provider = provider,
            huggingFaceToken = huggingFaceToken,
            huggingFaceModel = huggingFaceModel
        )
    }

    /**
     * Save LLM preferences.
     * @param preferences The preferences to save.
     */
    fun savePreferences(preferences: LlmPreferences) {
        settings.putString(KEY_PROVIDER, preferences.provider.name)
        settings.putString(KEY_HUGGING_FACE_TOKEN, preferences.huggingFaceToken)
        settings.putString(KEY_HUGGING_FACE_MODEL, preferences.huggingFaceModel)
    }

    /**
     * Get the currently selected provider.
     */
    fun getSelectedProvider(): LlmProvider {
        val providerName = settings.getStringOrNull(KEY_PROVIDER) ?: LlmProvider.OPENROUTER.name
        return LlmProvider.fromName(providerName)
    }

    /**
     * Set the selected provider.
     */
    fun setSelectedProvider(provider: LlmProvider) {
        settings.putString(KEY_PROVIDER, provider.name)
    }

    /**
     * Get the Hugging Face API token.
     */
    fun getHuggingFaceToken(): String {
        return settings.getStringOrNull(KEY_HUGGING_FACE_TOKEN) ?: ""
    }

    /**
     * Set the Hugging Face API token.
     */
    fun setHuggingFaceToken(token: String) {
        settings.putString(KEY_HUGGING_FACE_TOKEN, token)
    }

    /**
     * Get the Hugging Face model ID.
     */
    fun getHuggingFaceModel(): String {
        return settings.getStringOrNull(KEY_HUGGING_FACE_MODEL)
            ?: LlmPreferences.DEFAULT_HUGGING_FACE_MODEL
    }

    /**
     * Set the Hugging Face model ID.
     */
    fun setHuggingFaceModel(model: String) {
        settings.putString(KEY_HUGGING_FACE_MODEL, model)
    }

    /**
     * Clear all LLM preferences (reset to defaults).
     */
    fun clearPreferences() {
        settings.remove(KEY_PROVIDER)
        settings.remove(KEY_HUGGING_FACE_TOKEN)
        settings.remove(KEY_HUGGING_FACE_MODEL)
    }

    /**
     * Check if Hugging Face is properly configured.
     */
    fun isHuggingFaceConfigured(): Boolean {
        return getHuggingFaceToken().isNotBlank()
    }
}
