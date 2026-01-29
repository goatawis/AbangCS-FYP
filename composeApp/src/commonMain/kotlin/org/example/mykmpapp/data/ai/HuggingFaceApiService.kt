package org.example.mykmpapp.data.ai

import org.example.mykmpapp.data.ai.model.ChatCompletionRequest
import org.example.mykmpapp.data.ai.model.ChatCompletionResponse

/**
 * Interface for the Hugging Face Inference API service.
 *
 * This interface defines the contract for interacting with the Hugging Face API,
 * specifically for chat completion requests using their OpenAI-compatible endpoint.
 */
interface HuggingFaceApiService {
    /**
     * Creates a chat completion using the Hugging Face Inference API.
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

    /**
     * Updates the API token used for authentication.
     *
     * @param token The new Hugging Face API token.
     */
    fun updateToken(token: String)

    /**
     * Updates the model ID to use for completions.
     *
     * @param modelId The Hugging Face model ID (e.g., "mistralai/Mistral-7B-Instruct-v0.3").
     */
    fun updateModel(modelId: String)
}
