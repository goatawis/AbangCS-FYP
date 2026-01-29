package org.example.mykmpapp.data.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.random.Random

/**
 * Data class representing a chat message in a conversation.
 * 
 * Messages can be from users, AI assistants, or system notifications.
 * They can represent regular text messages, typing indicators, or error messages.
 * They can also contain file attachments.
 * 
 * This class is marked as [Immutable] to optimize Compose recompositions.
 */
@Immutable
data class Message(
    /**
     * Unique identifier for the message.
     */
    val id: String,

    /**
     * The ID of the conversation this message belongs to.
     */
    val conversationId: String,

    /**
     * The text content of the message.
     * May be empty for typing indicator messages.
     */
    val content: String,

    /**
     * Timestamp when the message was created.
     */
    val timestamp: Instant,

    /**
     * Identifier of the author who sent the message.
     * Common values include "user", "assistant", and "system".
     */
    val authorId: String,

    /**
     * Flag indicating whether the message is from a user (true) or from an AI/system (false).
     */
    val isFromUser: Boolean,

    /**
     * Flag indicating whether this message represents an error.
     * Error messages are typically displayed differently in the UI.
     */
    val isError: Boolean = false,

    /**
     * Flag indicating whether this message represents a typing indicator.
     * Typing indicators show that the AI is "thinking" or generating a response.
     */
    val isTyping: Boolean = false,

    /**
     * Optional file attachment for the message.
     */
    val attachment: Attachment? = null,

    /**
     * Flag indicating whether this message contains an AI-generated report.
     * Report messages are displayed with special formatting and action buttons.
     */
    val isReport: Boolean = false,

    /**
     * Optional ID of the generated report associated with this message.
     * Used to link report messages to their full report data.
     */
    val reportId: String? = null
) {
    companion object {
        /**
         * Creates a new message from the user.
         * 
         * @param content The text content of the message.
         * @param authorId The identifier of the user, defaults to "user".
         * @param attachment Optional file attachment.
         * @return A new [Message] instance representing a user message.
         */
        fun createUserMessage(
            content: String,
            conversationId: String,
            authorId: String = "user",
            attachment: Attachment? = null
        ): Message = Message(
            id = generateId(),
            conversationId = conversationId,
            content = content,
            timestamp = Clock.System.now(),
            authorId = authorId,
            isFromUser = true,
            attachment = attachment
        )

        /**
         * Creates a new message from the AI assistant.
         * 
         * @param content The text content of the message.
         * @param authorId The identifier of the AI assistant, defaults to "assistant".
         * @return A new [Message] instance representing an AI assistant message.
         */
        fun createAiMessage(
            content: String,
            conversationId: String,
            authorId: String = "assistant"
        ): Message = Message(
            id = generateId(),
            conversationId = conversationId,
            content = content,
            timestamp = Clock.System.now(),
            authorId = authorId,
            isFromUser = false
        )

        /**
         * Creates a typing indicator message for the AI assistant.
         * This is used to show that the AI is "thinking" or generating a response.
         * 
         * @param authorId The identifier of the AI assistant, defaults to "assistant".
         * @return A new [Message] instance representing a typing indicator.
         */
        fun createTypingIndicator(
            conversationId: String,
            authorId: String = "assistant"
        ): Message = Message(
            id = generateId(),
            conversationId = conversationId,
            content = "",
            timestamp = Clock.System.now(),
            authorId = authorId,
            isFromUser = false,
            isTyping = true
        )

        /**
         * Creates an error message to display when something goes wrong.
         *
         * @param content The error message text, defaults to a generic error message.
         * @param authorId The identifier of the system, defaults to "system".
         * @return A new [Message] instance representing an error message.
         */
        fun createErrorMessage(
            conversationId: String,
            content: String = "An error occurred. Please try again.",
            authorId: String = "system"
        ): Message = Message(
            id = generateId(),
            conversationId = conversationId,
            content = content,
            timestamp = Clock.System.now(),
            authorId = authorId,
            isFromUser = false,
            isError = true
        )

        /**
         * Creates a report message containing an AI-generated report.
         * Report messages are displayed with special formatting and action buttons.
         *
         * @param content The report content (can be a summary or preview).
         * @param reportId The ID of the generated report for linking.
         * @param conversationId The ID of the conversation.
         * @param authorId The identifier of the system, defaults to "ai-reports".
         * @return A new [Message] instance representing a report message.
         */
        fun createReportMessage(
            content: String,
            reportId: String,
            conversationId: String,
            authorId: String = "ai-reports"
        ): Message = Message(
            id = generateId(),
            conversationId = conversationId,
            content = content,
            timestamp = Clock.System.now(),
            authorId = authorId,
            isFromUser = false,
            isReport = true,
            reportId = reportId
        )

        /**
         * Generates a unique ID for a message using timestamp and random number.
         * 
         * @return A string ID in the format "timestamp-randomNumber".
         */
        private fun generateId(): String {
            val timestamp = Clock.System.now().toEpochMilliseconds()
            val random = Random.nextInt(0, 1000000)
            return "$timestamp-$random"
        }
    }
}

/**
 * Data class representing a file attachment in a message.
 */
@Immutable
data class Attachment(
    /**
     * The name of the file.
     */
    val fileName: String,

    /**
     * The size of the file in bytes.
     */
    val fileSize: Long,

    /**
     * The MIME type of the file (e.g., "image/png", "application/pdf").
     */
    val mimeType: String,

    /**
     * The path or URL to the file.
     */
    val filePath: String
)
