package org.example.mykmpapp.data.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * Enum class representing different AI persona types available in the application.
 * Each persona has a specific system prompt that shapes the AI's behavior.
 */
enum class PersonaType(val displayName: String) {
    BUSINESS_ANALYST("Business Analyst"),
    PRICING_STRATEGIST("Pricing Strategist"),
    NONE("General Assistant")
}

/**
 * Data class representing a conversation thread between users and/or AI.
 * 
 * A conversation contains messages exchanged between participants and tracks
 * metadata such as creation time and last update time.
 * 
 * This class is marked as [Immutable] to optimize Compose recompositions.
 */
@Immutable
data class Conversation(
    /**
     * Unique identifier for the conversation.
     */
    val id: String,

    /**
     * The title or name of the conversation.
     */
    val title: String,

    /**
     * List of messages in the conversation, ordered chronologically.
     */
    val messages: List<Message>,

    /**
     * Set of participant IDs involved in the conversation.
     */
    val participants: Set<String>,

    /**
     * Timestamp when the conversation was created.
     */
    val createdAt: Instant,

    /**
     * Timestamp when the conversation was last updated.
     */
    val updatedAt: Instant,

    /**
     * The AI persona type for this conversation.
     * Determines which system prompt is used for AI responses.
     * Nullable for backward compatibility with existing conversations.
     */
    val personaType: PersonaType? = null
) {
    companion object {
        /**
         * Creates a new empty conversation with optional initial message.
         *
         * @param title The title for the new conversation, defaults to "New Conversation".
         * @param initialMessage Optional initial message to include in the conversation.
         * @param personaType The AI persona type for this conversation.
         * @return A new [Conversation] instance.
         */
        fun createNew(
            title: String = "New Conversation",
            initialMessage: Message? = null,
            personaType: PersonaType? = null
        ): Conversation {
            val now = Clock.System.now()
            val messages = if (initialMessage != null) listOf(initialMessage) else emptyList()
            val participants = messages.map { it.authorId }.toSet()

            return Conversation(
                id = generateId(),
                title = title,
                messages = messages,
                participants = participants,
                createdAt = now,
                updatedAt = now,
                personaType = personaType
            )
        }

        /**
         * Creates a new conversation with a welcome message from an AI assistant.
         * Note: With persona selector enabled, this creates an empty conversation.
         * The AI introduction is generated after persona selection.
         *
         * @param title The title for the new conversation, defaults to "New Conversation".
         * @param personaType The AI persona type for this conversation.
         * @return A new [Conversation] instance.
         */
        fun createWithWelcomeMessage(
            title: String = "New Conversation",
            personaType: PersonaType? = null
        ): Conversation {
            val conversationId = generateId()
            val now = Clock.System.now()

            return Conversation(
                id = conversationId,
                title = title,
                messages = emptyList(),  // Start with empty messages - persona selector will show
                participants = emptySet(),
                createdAt = now,
                updatedAt = now,
                personaType = personaType
            )
        }

        /**
         * Generates a unique ID for a conversation using timestamp and random number.
         * 
         * @return A string ID in the format "timestamp-randomNumber".
         */
        private fun generateId(): String {
            val timestamp = Clock.System.now().toEpochMilliseconds()
            val random = kotlin.random.Random.nextInt(0, 1000000)
            return "$timestamp-$random"
        }
    }

    /**
     * Adds a message to the conversation and returns a new Conversation instance.
     * This method maintains immutability by returning a new instance rather than
     * modifying the current one.
     * 
     * @param message The message to add to the conversation.
     * @return A new [Conversation] instance with the added message.
     */
    fun addMessage(message: Message): Conversation {
        val newMessages = messages + message
        val newParticipants = participants + message.authorId

        return copy(
            messages = newMessages,
            participants = newParticipants,
            updatedAt = Clock.System.now()
        )
    }

    /**
     * Returns the last message in the conversation, or null if there are no messages.
     * 
     * @return The most recent [Message] or null if the conversation is empty.
     */
    fun lastMessage(): Message? = messages.lastOrNull()
}
