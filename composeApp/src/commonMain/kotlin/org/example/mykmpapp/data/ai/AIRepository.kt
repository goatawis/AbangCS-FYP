package org.example.mykmpapp.data.ai

import org.example.mykmpapp.data.ai.model.Message

/**
 * Enum class representing the available AI models.
 */
enum class AIModel(val displayName: String) {
    DEEPSEEK("DeepSeek R1 0528"),
    GEMMA_3("Gemma 3 27B"),
    LLAMA_3_2("Llama 3.2 3B"),

    GEMINI_2_5_FLASH_LITE("Gemini 2.5 Flash Lite")
}

/**
 * Repository interface for AI-related operations.
 * 
 * This interface defines the contract for interacting with AI services,
 * including generating responses to user messages using different models.
 */
interface AIRepository {
    /**
     * Generates a response to a user message using the specified AI service.
     *
     * @param conversationHistory The history of the conversation as a list of messages.
     * @param userMessage The latest message from the user.
     * @param model The AI model to use for generating the response.
     * @param systemPrompt Optional system prompt to define the AI's behavior and persona.
     * @return The AI-generated response message.
     * @throws Exception if the AI service request fails.
     */
    suspend fun generateResponse(
        conversationHistory: List<Message>,
        userMessage: String,
        model: AIModel = AIModel.GEMMA_3,
        systemPrompt: String? = null
    ): String
    
    /**
     * Cancels any ongoing AI requests.
     * 
     * This method should be called when the user cancels a request or when
     * the application is shutting down to ensure proper cleanup.
     */
    fun cancelRequests()
}