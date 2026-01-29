package org.example.mykmpapp.data.ai.model

import kotlinx.serialization.Serializable

/**
 * Data class representing a message in the conversation.
 * 
 * @property role The role of the message sender (e.g., "user", "assistant", "system").
 * @property content The content of the message.
 */
@Serializable
data class Message(
    val role: String? = null,
    val content: String
)

/**
 * Data class representing a chat completion request.
 * 
 * @property model The model to use for the completion.
 * @property messages The list of messages in the conversation.
 * @property temperature The sampling temperature to use.
 * @property maxTokens The maximum number of tokens to generate.
 * @property stream Whether to stream the response.
 */
@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double = 0.7,
    val maxTokens: Int? = null,
    val stream: Boolean = false
)

/**
 * Data class representing a chat completion response choice.
 * 
 * @property index The index of the choice.
 * @property message The message content of the choice.
 * @property finishReason The reason the model stopped generating tokens.
 */
@Serializable
data class Choice(
    val index: Int,
    val message: Message,
    val finishReason: String? = null
)

/**
 * Data class representing usage information for the API call.
 * 
 * @property promptTokens The number of tokens in the prompt.
 * @property completionTokens The number of tokens in the completion.
 * @property totalTokens The total number of tokens used.
 */
@Serializable
data class Usage(
    val promptTokens: Int? = null,
    val completionTokens: Int? = null,
    val totalTokens: Int? = null
)

/**
 * Data class representing a chat completion response.
 * 
 * @property id The unique identifier for the response.
 * @property object The object type (e.g., "chat.completion").
 * @property created The timestamp when the response was created.
 * @property model The model used for the completion.
 * @property choices The list of choices in the response.
 * @property usage The usage information for the API call.
 */
@Serializable
data class ChatCompletionResponse(
    val id: String? = null,
    val `object`: String? = null,
    val created: Long? = null,
    val model: String? = null,
    val choices: List<Choice>? = null,
    val usage: Usage? = null
)

/**
 * Data class representing an error response from the API.
 * 
 * @property message The error message.
 * @property type The type of error.
 * @property param The parameter related to the error.
 * @property code The error code.
 */
@Serializable
data class ErrorResponse(
    val message: String,
    val type: String? = null,
    val param: String? = null,
    val code: String? = null
)