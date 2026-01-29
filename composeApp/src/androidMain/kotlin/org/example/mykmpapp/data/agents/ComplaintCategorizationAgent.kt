package org.example.mykmpapp.data.agents

import android.util.Log
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.example.mykmpapp.data.model.complaint.ComplaintPriority
import org.example.mykmpapp.data.model.complaint.IssueCategory

/**
 * Result of AI categorization
 */
data class CategorizationResult(
    val category: IssueCategory,
    val priority: ComplaintPriority
)

/**
 * Agent responsible for categorizing complaints using Hugging Face LLM
 */
class ComplaintCategorizationAgent(
    private val apiToken: String,
    private val modelId: String
) {
    companion object {
        private const val TAG = "ComplaintCategorizationAgent"
        private const val BASE_URL = "https://router.huggingface.co/v1/chat/completions"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
    }

    /**
     * Categorize a complaint and assign priority
     */
    suspend fun categorize(description: String): Result<CategorizationResult> = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "Categorizing complaint...")
            Log.d(TAG, "Description: ${description.take(100)}...")

            val prompt = buildCategorizationPrompt(description)

            val response = httpClient.post(BASE_URL) {
                headers {
                    append(HttpHeaders.Authorization, "Bearer $apiToken")
                    append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                }
                setBody(ChatRequest(
                    model = modelId,
                    messages = listOf(
                        ChatMessage(role = "user", content = prompt)
                    ),
                    temperature = 0.3, // Lower for consistent categorization
                    maxTokens = 100
                ))
            }

            val responseBody = response.bodyAsText()
            Log.d(TAG, "Response status: ${response.status}")
            Log.d(TAG, "Response: ${responseBody.take(500)}...")

            if (!response.status.isSuccess()) {
                throw Exception("API error: ${response.status} - $responseBody")
            }

            // Parse response
            val chatResponse = json.decodeFromString<ChatResponse>(responseBody)
            val generatedText = chatResponse.choices?.firstOrNull()?.message?.content
                ?: throw Exception("Empty response from LLM")

            Log.d(TAG, "Generated text: $generatedText")

            // Parse the categorization result
            val result = parseCategorizationResponse(generatedText)

            Log.i(TAG, "Categorization complete: ${result.category.displayName}, ${result.priority.displayName}")

            Result.success(result)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to categorize complaint: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Build the prompt for categorization
     */
    private fun buildCategorizationPrompt(description: String): String = """
You are a customer service AI assistant. Analyze this customer complaint and classify it.

## COMPLAINT
"$description"

## CATEGORIES (choose one)
- Delivery Issue: Problems with shipping, delivery delays, lost packages
- Product Quality: Defective items, wrong items, damaged goods
- Billing/Payment: Incorrect charges, payment failures, refund issues
- Order Status: Questions about order progress, tracking
- Refund Request: Customer wants money back
- Other: Doesn't fit above categories

## PRIORITY LEVELS
- Low: General inquiry, not urgent
- Medium: Issue affecting customer but not critical
- High: Significant problem requiring prompt attention

### EXAMPLES (Follow this pattern)
Input: "I ordered this headset 3 weeks ago and it still hasn't arrived. I need it for work tomorrow! This is ridiculous."
Output: {"category": "Delivery Issue", "priority": "High"}

Input: "Hi, I was just wondering if this coffee machine comes with a warranty?"
Output: {"category": "Other", "priority": "Low"}

Input: "The shoes I received are size 8, but I ordered size 9. I'd like to exchange them."
Output: {"category": "Product Quality", "priority": "Medium"}

## OUTPUT FORMAT
Respond ONLY with valid JSON:
```json
{"category": "Delivery Issue", "priority": "Medium"}
```

Classify now:
""".trimIndent()

    /**
     * Strip <think>...</think> tags from reasoning model outputs
     */
    private fun stripThinkingTags(text: String): String {
        val thinkRegex = Regex("<think>[\\s\\S]*?</think>", RegexOption.IGNORE_CASE)
        val cleaned = text.replace(thinkRegex, "").trim()

        val unclosedThinkRegex = Regex("<think>[\\s\\S]*", RegexOption.IGNORE_CASE)
        val finalCleaned = if (cleaned.contains("<think>", ignoreCase = true)) {
            cleaned.replace(unclosedThinkRegex, "").trim()
        } else {
            cleaned
        }

        return finalCleaned.ifEmpty { text }
    }

    /**
     * Parse the categorization response from LLM output
     */
    private fun parseCategorizationResponse(text: String): CategorizationResult {
        Log.d(TAG, "Parsing categorization response")

        // Strip any <think> tags from reasoning models
        val cleanedText = stripThinkingTags(text)
        Log.d(TAG, "Cleaned text: ${cleanedText.take(200)}...")

        // Try to find JSON in the response
        val jsonText = extractJsonFromResponse(cleanedText)

        return try {
            val parsed = json.decodeFromString<CategorizationLlmResponse>(jsonText)
            CategorizationResult(
                category = IssueCategory.fromDisplayName(parsed.category),
                priority = ComplaintPriority.fromDisplayName(parsed.priority)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse JSON, using defaults: ${e.message}")
            // Fallback to defaults
            CategorizationResult(
                category = IssueCategory.OTHER,
                priority = ComplaintPriority.MEDIUM
            )
        }
    }

    /**
     * Extract JSON from response text
     */
    private fun extractJsonFromResponse(text: String): String {
        // Try to find JSON in markdown code block
        val jsonBlockRegex = Regex("```(?:json)?\\s*([\\s\\S]*?)```")
        val match = jsonBlockRegex.find(text)
        if (match != null) {
            return match.groupValues[1].trim()
        }

        // Try to find JSON object directly
        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return text.substring(firstBrace, lastBrace + 1)
        }

        return text.trim()
    }

    // Request/Response models for Hugging Face API
    @Serializable
    private data class ChatRequest(
        val model: String,
        val messages: List<ChatMessage>,
        val temperature: Double = 0.3,
        @kotlinx.serialization.SerialName("max_tokens")
        val maxTokens: Int? = null
    )

    @Serializable
    private data class ChatMessage(
        val role: String,
        val content: String
    )

    @Serializable
    private data class ChatResponse(
        val choices: List<ChatChoice>? = null,
        val error: String? = null
    )

    @Serializable
    private data class ChatChoice(
        val message: ChatMessage,
        val index: Int? = null,
        @kotlinx.serialization.SerialName("finish_reason")
        val finishReason: String? = null
    )

    @Serializable
    private data class CategorizationLlmResponse(
        val category: String,
        val priority: String
    )
}
