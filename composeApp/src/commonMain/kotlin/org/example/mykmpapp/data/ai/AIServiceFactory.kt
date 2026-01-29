package org.example.mykmpapp.data.ai

import org.example.mykmpapp.data.model.LlmProvider

/**
 * Factory for creating AI API services based on the selected model and provider.
 *
 * This factory provides a way to create the appropriate API service
 * implementation based on the selected AI model and LLM provider.
 */
object AIServiceFactory {

    // Cached service instances
    private var openRouterService: DeepseekApiService? = null
    private var huggingFaceService: HuggingFaceApiService? = null

    /**
     * Creates an AI API service based on the selected model.
     * Uses OpenRouter as the default provider.
     *
     * @param model The AI model for which to create the service.
     * @return The appropriate AI API service implementation.
     */
    fun createAIService(model: AIModel): DeepseekApiService {
        return getOrCreateOpenRouterService()
    }

    /**
     * Creates an AI API service based on the selected provider.
     *
     * @param provider The LLM provider to use.
     * @param huggingFaceToken The Hugging Face API token (required for HuggingFace provider).
     * @param huggingFaceModel The Hugging Face model ID.
     * @return A service that can handle chat completions.
     */
    fun createServiceForProvider(
        provider: LlmProvider,
        huggingFaceToken: String = "",
        huggingFaceModel: String = HuggingFaceApiServiceImpl.DEFAULT_MODEL
    ): ChatCompletionService {
        return when (provider) {
            LlmProvider.OPENROUTER -> OpenRouterChatService(getOrCreateOpenRouterService())
            LlmProvider.HUGGING_FACE -> HuggingFaceChatService(
                getOrCreateHuggingFaceService(huggingFaceToken, huggingFaceModel)
            )
        }
    }

    /**
     * Gets or creates the OpenRouter service instance.
     */
    private fun getOrCreateOpenRouterService(): DeepseekApiService {
        if (openRouterService == null) {
            openRouterService = DeepseekApiServiceImpl()
        }
        return openRouterService!!
    }

    /**
     * Gets or creates the Hugging Face service instance.
     */
    private fun getOrCreateHuggingFaceService(
        token: String,
        model: String
    ): HuggingFaceApiService {
        val service = huggingFaceService
        if (service == null) {
            huggingFaceService = HuggingFaceApiServiceImpl(token, model)
        } else {
            // Update token and model if they changed
            service.updateToken(token)
            service.updateModel(model)
        }
        return huggingFaceService!!
    }

    /**
     * Clears cached service instances.
     * Call this when settings change or on cleanup.
     */
    fun clearCache() {
        openRouterService?.cancelRequests()
        huggingFaceService?.cancelRequests()
        openRouterService = null
        huggingFaceService = null
    }
}

/**
 * Unified interface for chat completion services.
 * Abstracts the differences between OpenRouter and Hugging Face APIs.
 */
interface ChatCompletionService {
    suspend fun createChatCompletion(
        request: org.example.mykmpapp.data.ai.model.ChatCompletionRequest
    ): org.example.mykmpapp.data.ai.model.ChatCompletionResponse

    fun cancelRequests()
}

/**
 * Wrapper for OpenRouter service to implement ChatCompletionService.
 */
class OpenRouterChatService(
    private val service: DeepseekApiService
) : ChatCompletionService {
    override suspend fun createChatCompletion(
        request: org.example.mykmpapp.data.ai.model.ChatCompletionRequest
    ): org.example.mykmpapp.data.ai.model.ChatCompletionResponse {
        return service.createChatCompletion(request)
    }

    override fun cancelRequests() {
        service.cancelRequests()
    }
}

/**
 * Wrapper for Hugging Face service to implement ChatCompletionService.
 */
class HuggingFaceChatService(
    private val service: HuggingFaceApiService
) : ChatCompletionService {
    override suspend fun createChatCompletion(
        request: org.example.mykmpapp.data.ai.model.ChatCompletionRequest
    ): org.example.mykmpapp.data.ai.model.ChatCompletionResponse {
        return service.createChatCompletion(request)
    }

    override fun cancelRequests() {
        service.cancelRequests()
    }
}
