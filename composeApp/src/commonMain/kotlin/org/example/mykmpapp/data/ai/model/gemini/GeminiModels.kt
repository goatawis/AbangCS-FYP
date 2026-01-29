package org.example.mykmpapp.data.ai.model.gemini

import kotlinx.serialization.Serializable

/**
 * Data class representing a message part in Google Gemini API.
 * 
 * @property text The text content of the message part.
 */
@Serializable
data class Part(
    val text: String
)

/**
 * Data class representing a message in Google Gemini API.
 * 
 * @property role The role of the message sender (e.g., "user", "model").
 * @property parts The list of parts that make up the message content.
 */
@Serializable
data class Content(
    val role: String,
    val parts: List<Part>
)

/**
 * Data class representing a chat completion request for Google Gemini API.
 * 
 * @property contents The list of messages in the conversation.
 * @property generationConfig Configuration for text generation.
 */
@Serializable
data class GeminiChatRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null
)

/**
 * Data class representing generation configuration for Google Gemini API.
 * 
 * @property temperature The sampling temperature to use.
 * @param maxOutputTokens The maximum number of tokens to generate.
 */
@Serializable
data class GenerationConfig(
    val temperature: Double? = null,
    val maxOutputTokens: Int? = null
)

/**
 * Data class representing a candidate in Google Gemini API response.
 * 
 * @property content The content of the candidate.
 * @property finishReason The reason the model stopped generating tokens.
 */
@Serializable
data class Candidate(
    val content: Content,
    val finishReason: String? = null
)

/**
 * Data class representing a chat completion response from Google Gemini API.
 * 
 * @property candidates The list of candidate responses.
 * @property promptFeedback Feedback on the prompt.
 */
@Serializable
data class GeminiChatResponse(
    val candidates: List<Candidate>? = null,
    val promptFeedback: PromptFeedback? = null
)

/**
 * Data class representing prompt feedback in Google Gemini API response.
 * 
 * @property safetyRatings Safety ratings for the prompt.
 */
@Serializable
data class PromptFeedback(
    val safetyRatings: List<SafetyRating>? = null
)

/**
 * Data class representing a safety rating in Google Gemini API response.
 * 
 * @property category The safety category.
 * @property probability The probability of the safety concern.
 */
@Serializable
data class SafetyRating(
    val category: String,
    val probability: String
)