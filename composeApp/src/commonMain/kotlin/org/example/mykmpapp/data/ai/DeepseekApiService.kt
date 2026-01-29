package org.example.mykmpapp.data.ai

import org.example.mykmpapp.data.ai.model.ChatCompletionRequest
import org.example.mykmpapp.data.ai.model.ChatCompletionResponse

/**
 * Interface for the Deepseek API service.
 * 
 * This interface defines the contract for interacting with the Deepseek API,
 * specifically for chat completion requests.
 */
interface DeepseekApiService {
    /**
     * Creates a chat completion using the Deepseek API.
     * 
     * @param request The chat completion request containing the conversation history
     *                and other parameters.
     * @return The chat completion response with the AI-generated message.
     * @throws Exception if the API request fails.
     */
    suspend fun createChatCompletion(request: ChatCompletionRequest): ChatCompletionResponse
    
    /**
     * Cancels any ongoing API requests.
     * 
     * This method should be called when the user cancels a request or when
     * the application is shutting down to ensure proper cleanup.
     */
    fun cancelRequests()
}