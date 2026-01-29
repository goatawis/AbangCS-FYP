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
import org.example.mykmpapp.data.ai.model.ChatCompletionRequest
import org.example.mykmpapp.data.ai.model.ChatCompletionResponse
import org.example.mykmpapp.data.ai.model.ErrorResponse

/**
 * Implementation of the DeepSeek API service using Ktor.
 * 
 * This class provides the actual implementation for making HTTP requests
 * to the OpenRouter API for DeepSeek chat completions.
 */
class DeepseekApiServiceImpl : DeepseekApiService {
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
     * Creates a chat completion using the OpenRouter API with DeepSeek model.
     * 
     * @param request The chat completion request containing the conversation history
     *                and other parameters.
     * @return The chat completion response with the AI-generated message.
     * @throws Exception if the API request fails.
     */
    override suspend fun createChatCompletion(request: ChatCompletionRequest): ChatCompletionResponse {
        return try {
            // Use OpenRouter endpoint
            val url = "${AIConfig.OPENROUTER_BASE_URL}/chat/completions"

            // Use the model from the request (already set in AIRepositoryImpl)
            val openRouterRequest = request
            
            val response = client.post(url) {
                header("Authorization", "Bearer ${AIConfig.DEEPSEEK_API_KEY}")
                header("Content-Type", AIConfig.CONTENT_TYPE)
                // Add required headers for OpenRouter
                header("HTTP-Referer", "MyKMPApp2025")
                header("X-Title", "MyKMPApp2025")
                contentType(ContentType.Application.Json)
                setBody(openRouterRequest)
            }
            
            // Check if the response is successful
            if (response.status.value in 200..299) {
                val deepseekResponse = response.body<ChatCompletionResponse>()
                convertToStandardResponse(deepseekResponse, openRouterRequest.model)
            } else {
                // Try to parse the error response
                val errorText = response.bodyAsText()
                try {
                    val errorResponse = Json.decodeFromString<ErrorResponse>(errorText)
                    throw Exception("API Error: ${errorResponse.message}")
                } catch (e: Exception) {
                    // If we can't parse the error, throw a generic error
                    throw Exception("API Error: ${response.status} - $errorText")
                }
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
     * Converts a DeepSeek response to standard format.
     * 
     * @param response The DeepSeek formatted response.
     * @param model The model used for the request.
     * @return The standard chat completion response.
     */
    private fun convertToStandardResponse(response: ChatCompletionResponse, model: String): ChatCompletionResponse {
        return response.copy(model = model)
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