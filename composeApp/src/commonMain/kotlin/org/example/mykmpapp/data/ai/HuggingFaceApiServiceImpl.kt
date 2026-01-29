package org.example.mykmpapp.data.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.example.mykmpapp.data.ai.model.ChatCompletionRequest
import org.example.mykmpapp.data.ai.model.ChatCompletionResponse

/**
 * Implementation of the Hugging Face Inference API service using Ktor.
 *
 * This class provides the actual implementation for making HTTP requests
 * to the Hugging Face Router API for chat completions (OpenAI-compatible format).
 *
 * @param apiToken The Hugging Face API token for authentication.
 * @param modelId The model ID to use (default: Qwen3-4B-customer-support).
 */
class HuggingFaceApiServiceImpl(
    private var apiToken: String = "",
    private var modelId: String = DEFAULT_MODEL
) : HuggingFaceApiService {

    companion object {
        // New Hugging Face Router API uses OpenAI-compatible endpoint
        const val BASE_URL = "https://router.huggingface.co/v1"
        const val DEFAULT_MODEL = "ragib01/Qwen3-4B-customer-support"
    }

    private var client: HttpClient = createClient()

    private fun createClient(): HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
        install(Logging) {
            level = LogLevel.NONE // Set to HEADERS or BODY for debugging
        }
    }

    /**
     * Creates a chat completion using the Hugging Face Router API.
     *
     * Uses the OpenAI-compatible chat completions endpoint.
     */
    override suspend fun createChatCompletion(request: ChatCompletionRequest): ChatCompletionResponse {
        if (apiToken.isBlank()) {
            throw Exception("Hugging Face API token is not configured")
        }

        return try {
            // Use the OpenAI-compatible chat completions endpoint
            val url = "$BASE_URL/chat/completions"

            // Create request with the model specified
            val hfRequest = ChatCompletionRequest(
                model = modelId,
                messages = request.messages,
                temperature = request.temperature,
                maxTokens = request.maxTokens,
                stream = false
            )

            val response = client.post(url) {
                header("Authorization", "Bearer $apiToken")
                contentType(ContentType.Application.Json)
                setBody(hfRequest)
            }

            if (response.status.value in 200..299) {
                response.body<ChatCompletionResponse>()
            } else {
                val errorText = response.bodyAsText()
                handleErrorResponse(response.status.value, errorText)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message?.contains("Hugging Face") == true) {
                throw e
            }
            throw Exception("Hugging Face API Error: ${e.message}")
        }
    }

    /**
     * Handles error responses from the Hugging Face API.
     */
    private fun handleErrorResponse(statusCode: Int, errorText: String): Nothing {
        val errorMessage = try {
            val json = Json { ignoreUnknownKeys = true }
            val errorResponse = json.decodeFromString<HuggingFaceErrorResponse>(errorText)
            errorResponse.error?.message ?: errorResponse.message ?: errorText
        } catch (e: Exception) {
            errorText
        }

        when (statusCode) {
            401 -> throw Exception("Invalid Hugging Face API token")
            403 -> throw Exception("Access denied. Check your API token permissions.")
            404 -> throw Exception("Model not found: $modelId. Please check the model ID.")
            422 -> throw Exception("Invalid request format: $errorMessage")
            429 -> throw Exception("Rate limit exceeded. Please try again later.")
            503 -> throw Exception("Model is loading. Please try again in a few seconds.")
            else -> throw Exception("Hugging Face API Error ($statusCode): $errorMessage")
        }
    }

    override fun cancelRequests() {
        client.close()
        client = createClient()
    }

    override fun updateToken(token: String) {
        apiToken = token
    }

    override fun updateModel(modelId: String) {
        this.modelId = modelId
    }
}

/**
 * Error response structure from Hugging Face API.
 */
@Serializable
private data class HuggingFaceErrorResponse(
    val error: HuggingFaceError? = null,
    val message: String? = null
)

@Serializable
private data class HuggingFaceError(
    val message: String? = null,
    val type: String? = null
)
