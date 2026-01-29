package org.example.mykmpapp.di

import android.content.Context
import com.russhwolf.settings.Settings
import org.example.mykmpapp.data.agents.ComplaintCategorizationAgent
import org.example.mykmpapp.data.repository.ComplaintRepository
import org.example.mykmpapp.viewmodel.ComplaintViewModel

/**
 * Android-specific dependency injection container for Complaint features
 * Provides access to complaint submission and categorization services
 */
object MarketIntelligenceContainer {

    private var _complaintAgent: ComplaintCategorizationAgent? = null
    private var _complaintViewModel: ComplaintViewModel? = null
    private var _complaintRepository: ComplaintRepository? = null

    /**
     * Initializes the Complaint container
     * @param context Application context
     * @param geminiApiKey API key (unused, kept for API compatibility)
     * @param userId Current user ID (kept for future use)
     */
    fun initialize(context: Context, geminiApiKey: String, userId: String) {
        // Check settings for Hugging Face configuration
        val settings = Settings()
        val huggingFaceToken = settings.getStringOrNull("hugging_face_token") ?: ""
        val huggingFaceModel = settings.getStringOrNull("hugging_face_model") ?: "deepseek-ai/DeepSeek-R1:novita"

        // Get complaint repository from AppContainer
        _complaintRepository = AppContainer.databaseManager.complaintRepository

        // Initialize Complaint Categorization Agent (uses Hugging Face)
        _complaintAgent = ComplaintCategorizationAgent(
            apiToken = huggingFaceToken,
            modelId = huggingFaceModel
        )

        _complaintViewModel = ComplaintViewModel(
            repository = complaintRepository,
            categorizationAgent = complaintAgent
        )
    }

    /**
     * Check if the container is initialized
     */
    val isInitialized: Boolean
        get() = _complaintAgent != null

    /**
     * Gets the complaint categorization agent
     */
    val complaintAgent: ComplaintCategorizationAgent
        get() = _complaintAgent ?: throw IllegalStateException("MarketIntelligenceContainer not initialized")

    /**
     * Gets the complaint repository
     */
    val complaintRepository: ComplaintRepository
        get() = _complaintRepository ?: throw IllegalStateException("MarketIntelligenceContainer not initialized")

    /**
     * Gets the complaint view model
     */
    val complaintViewModel: ComplaintViewModel
        get() = _complaintViewModel ?: throw IllegalStateException("MarketIntelligenceContainer not initialized")

    /**
     * Update the LLM client settings (e.g., when user changes settings)
     */
    fun updateLlmSettings(context: Context, userId: String) {
        // Reinitialize with current settings
        initialize(context, "", userId)
    }

    /**
     * Clear all instances (for testing or cleanup)
     */
    fun clear() {
        _complaintAgent = null
        _complaintViewModel = null
        _complaintRepository = null
    }
}
