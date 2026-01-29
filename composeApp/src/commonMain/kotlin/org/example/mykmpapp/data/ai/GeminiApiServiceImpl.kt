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
import kotlinx.serialization.json.Json
import kotlin.OptIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import org.example.mykmpapp.data.ai.model.gemini.GeminiChatRequest
import org.example.mykmpapp.data.ai.model.gemini.GeminiChatResponse

/**
 * Implementation of the Google Gemini API service using Ktor.
 * 
 * This class provides the actual implementation for making HTTP requests
 * to the Google Gemini API for chat completions.
 */
@OptIn(ExperimentalTime::class)
class GeminiApiServiceImpl : DeepseekApiService {
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.NONE // Set to HEADERS or BODY for debugging
        }
    }
    
    /**
     * Creates a chat completion using the Google Gemini API.
     * 
     * @param request The chat completion request containing the conversation history
     *                and other parameters.
     * @return The chat completion response with the AI-generated message.
     * @throws Exception if the API request fails.
     */
    override suspend fun createChatCompletion(request: org.example.mykmpapp.data.ai.model.ChatCompletionRequest): org.example.mykmpapp.data.ai.model.ChatCompletionResponse {
        return try {
            // Convert the standard request to Google Gemini format
            val geminiRequest = convertToGeminiRequest(request)
            
            // Correct URL format for Google Gemini API based on the example
            // Format: {BASE_URL}/{MODEL_NAME}:generateContent
            val modelName = AIConfig.GEMINI_DEFAULT_MODEL.split("/").last()
            val url = "${AIConfig.GEMINI_BASE_URL}/models/$modelName:generateContent"
            
            val response = client.post(url) {
                // Use the correct header name for the API key based on the example
                header("X-goog-api-key", AIConfig.GEMINI_API_KEY)
                header("Content-Type", AIConfig.CONTENT_TYPE)
                contentType(ContentType.Application.Json)
                setBody(geminiRequest)
            }
            
            // Check if the response is successful
            if (response.status.value in 200..299) {
                val geminiResponse = response.body<GeminiChatResponse>()
                convertToStandardResponse(geminiResponse)
            } else {
                // Try to parse the error response
                val errorText = response.bodyAsText()
                throw Exception("API Error: ${response.status} - $errorText")
            }
        } catch (e: CancellationException) {
            // Re-throw cancellation exceptions
            throw e
        } catch (e: Exception) {
            // Handle any other exceptions
            throw Exception("Network Error: ${e.message}")
        }
    }
    
    /**
     * Converts a standard chat completion request to Google Gemini format.
     * 
     * @param request The standard chat completion request.
     * @return The Google Gemini formatted request.
     */
    private fun convertToGeminiRequest(request: org.example.mykmpapp.data.ai.model.ChatCompletionRequest): GeminiChatRequest {
        val geminiContents = request.messages.map { message ->
            org.example.mykmpapp.data.ai.model.gemini.Content(
                role = if (message.role == "user") "user" else "model",
                parts = listOf(org.example.mykmpapp.data.ai.model.gemini.Part(text = message.content))
            )
        }
        
        return GeminiChatRequest(
            contents = geminiContents,
            generationConfig = org.example.mykmpapp.data.ai.model.gemini.GenerationConfig(
                temperature = request.temperature,
                maxOutputTokens = request.maxTokens
            )
        )
    }
    
    /**
     * Converts a Google Gemini response to standard format.
     * 
     * @param response The Google Gemini formatted response.
     * @return The standard chat completion response.
     */
        private fun convertToStandardResponse(response: GeminiChatResponse): org.example.mykmpapp.data.ai.model.ChatCompletionResponse {
            val content = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
    
            return org.example.mykmpapp.data.ai.model.ChatCompletionResponse(
                id = "gemini-response-${Clock.System.now().toEpochMilliseconds()}",
                `object` = "chat.completion",
                created = Clock.System.now().toEpochMilliseconds() / 1000,
                model = AIConfig.GEMINI_DEFAULT_MODEL,
                choices = listOf(
                    org.example.mykmpapp.data.ai.model.Choice(
                        index = 0,
                        message = org.example.mykmpapp.data.ai.model.Message(
                            role = "assistant",
                            content = content
                        ),
                        finishReason = response.candidates?.firstOrNull()?.finishReason ?: "stop"
                    )
                ),
                usage = org.example.mykmpapp.data.ai.model.Usage(
                    promptTokens = 0,
                    completionTokens = 0,
                    totalTokens = 0
                )
            )
        }    
    /**
     * Cancels any ongoing API requests.
     * 
     * This method closes the HTTP client, which will cancel any ongoing requests.
     */
    override fun cancelRequests() {
        client.close()
    }
}