package org.example.mykmpapp.data.ai

import org.example.mykmpapp.data.ai.model.ChatCompletionRequest
import org.example.mykmpapp.data.ai.model.Message
import org.example.mykmpapp.data.model.LlmProvider
import org.example.mykmpapp.data.repository.LlmPreferencesRepository

/**
 * Implementation of the AI repository that supports multiple AI models and providers.
 *
 * This class provides the concrete implementation for generating AI responses
 * using different AI services based on the selected model and LLM provider.
 *
 * @param llmPreferencesRepository Repository for accessing user's LLM provider preferences.
 *                                  If null, defaults to OpenRouter.
 */
class AIRepositoryImpl(
    private val llmPreferencesRepository: LlmPreferencesRepository? = null
) : AIRepository {

    /**
     * Generates a response to a user message using the specified AI service.
     *
     * @param conversationHistory The history of the conversation as a list of messages.
     * @param userMessage The latest message from the user.
     * @param model The AI model to use for generating the response.
     * @param systemPrompt Optional system prompt to define the AI's behavior and persona.
     * @return The AI-generated response message.
     * @throws Exception if the API request fails.
     */
    override suspend fun generateResponse(
        conversationHistory: List<Message>,
        userMessage: String,
        model: AIModel,
        systemPrompt: String?
    ): String {
        // Build messages list with system prompt if provided
        val messages = buildList {
            // Add system prompt as first message if provided
            if (systemPrompt != null) {
                add(Message(role = "system", content = systemPrompt))
            }

            // Add conversation history
            addAll(conversationHistory)

            // Add new user message
            add(Message(role = "user", content = userMessage))
        }

        // Get user's provider preference
        val preferences = llmPreferencesRepository?.loadPreferences()
        val provider = preferences?.provider ?: LlmProvider.OPENROUTER

        // Create the appropriate API service based on the selected provider
        val chatService = AIServiceFactory.createServiceForProvider(
            provider = provider,
            huggingFaceToken = preferences?.huggingFaceToken ?: "",
            huggingFaceModel = preferences?.huggingFaceModel ?: ""
        )

        // Create the chat completion request with model-specific parameters
        val (modelName, temperature, maxTokens) = when (provider) {
            LlmProvider.OPENROUTER -> {
                // Use OpenRouter models
                when (model) {
                    AIModel.DEEPSEEK -> Triple(AIConfig.DEEPSEEK_DEFAULT_MODEL, 0.7, 1000)
                    AIModel.GEMMA_3 -> Triple(AIConfig.GEMMA_3_MODEL, 0.7, 1000)
                    AIModel.LLAMA_3_2 -> Triple(AIConfig.LLAMA_3_2_MODEL, 0.7, 1000)
                    AIModel.GEMINI_2_5_FLASH_LITE -> Triple(AIConfig.GEMINI_2_5_FLASH_LITE_MODEL, 0.7, 1000)
                }
            }
            LlmProvider.HUGGING_FACE -> {
                // Use Hugging Face model from preferences
                val hfModel = preferences?.huggingFaceModel
                    ?: HuggingFaceApiServiceImpl.DEFAULT_MODEL
                Triple(hfModel, 0.7, 1024)
            }
        }

        val request = ChatCompletionRequest(
            model = modelName,
            messages = messages,
            temperature = temperature,
            maxTokens = maxTokens
        )

        // Call the API service to get the response
        val response = chatService.createChatCompletion(request)

        // Return the content of the first choice
        return if (response.choices?.isNotEmpty() == true) {
            response.choices!![0].message.content
        } else {
            throw Exception("No response generated from AI")
        }
    }

    /**
     * Cancels any ongoing AI requests.
     *
     * This method cancels requests for all cached services.
     */
    override fun cancelRequests() {
        AIServiceFactory.clearCache()
    }
}
