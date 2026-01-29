package org.example.mykmpapp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import org.example.mykmpapp.data.model.Conversation
import org.example.mykmpapp.data.model.PersonaType
import org.example.mykmpapp.database.ChatDatabase
import kotlin.random.Random

/**
 * Repository class for managing conversation data operations.
 *
 * Provides methods to create, read, update, and delete conversations
 * using SQLDelight database operations with coroutines support.
 */
class ConversationRepository(private val database: ChatDatabase) {

    companion object {
        /**
         * Special conversation ID for AI-generated reports.
         * This conversation is used to post all automated reports.
         */
        const val AI_REPORTS_CONVERSATION_ID = "conv_ai_reports_system"
        const val AI_REPORTS_TITLE = "AI Reports"
    }
    
    /**
     * Observes all non-archived conversations as a Flow.
     * 
     * @return Flow of list of conversations ordered by most recent
     */
    fun observeConversations(): Flow<List<Conversation>> {
        return database.conversationQueries
            .selectAllConversations()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { dbConversations ->
                dbConversations.map { it.toConversation() }
            }
    }
    
    /**
     * Gets a specific conversation by ID.
     *
     * @param id The conversation ID
     * @return The conversation if found, null otherwise
     */
    suspend fun getConversationById(id: String): Conversation? = withContext(Dispatchers.Default) {
        database.conversationQueries
            .selectConversationById(id)
            .executeAsOneOrNull()
            ?.toConversation()
    }

    /**
     * Observes a specific conversation by ID as a Flow.
     *
     * @param id The conversation ID
     * @return Flow of the conversation (null if not found)
     */
    fun observeConversationById(id: String): Flow<Conversation?> {
        return database.conversationQueries
            .selectConversationById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { it?.toConversation() }
    }
    
    /**
     * Creates a new conversation.
     *
     * @param title The conversation title
     * @param personaType The AI persona type for this conversation
     * @return The created conversation
     */
    suspend fun createConversation(
        title: String,
        personaType: PersonaType? = null
    ): Conversation = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        val id = generateConversationId()

        database.conversationQueries.insertConversation(
            id = id,
            title = title,
            created_at = now,
            updated_at = now,
            is_archived = 0,
            persona_type = personaType?.name
        )

        Conversation(
            id = id,
            title = title,
            createdAt = Clock.System.now(),
            updatedAt = Clock.System.now(),
            messages = emptyList(),
            participants = emptySet(),
            personaType = personaType
        )
    }
    
    /**
     * Updates a conversation's title.
     * 
     * @param id The conversation ID
     * @param title The new title
     */
    suspend fun updateConversationTitle(id: String, title: String) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        database.conversationQueries.updateConversationTitle(
            title = title,
            updated_at = now,
            id = id
        )
    }
    
    /**
     * Updates a conversation's timestamp to mark it as recently active.
     * 
     * @param id The conversation ID
     */
    suspend fun updateConversationTimestamp(id: String) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        database.conversationQueries.updateConversationTimestamp(
            updated_at = now,
            id = id
        )
    }
    
    /**
     * Archives a conversation (soft delete).
     * 
     * @param id The conversation ID
     */
    suspend fun archiveConversation(id: String) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        database.conversationQueries.archiveConversation(
            updated_at = now,
            id = id
        )
    }
    
    /**
     * Permanently deletes a conversation and all its messages.
     * 
     * @param id The conversation ID
     */
    suspend fun deleteConversation(id: String) = withContext(Dispatchers.Default) {
        database.conversationQueries.deleteConversation(id)
    }
    
    /**
     * Gets the total count of non-archived conversations.
     *
     * @return The number of conversations
     */
    suspend fun getConversationCount(): Long = withContext(Dispatchers.Default) {
        database.conversationQueries.countConversations().executeAsOne()
    }

    /**
     * Gets or creates the special "AI Reports" system conversation.
     * This conversation is used to post all automated reports.
     *
     * @return The AI Reports conversation
     */
    suspend fun getOrCreateAiReportsConversation(): Conversation = withContext(Dispatchers.Default) {
        val existing = getConversationById(AI_REPORTS_CONVERSATION_ID)
        if (existing != null) {
            return@withContext existing
        }

        // Create the AI Reports conversation with a fixed ID
        val now = Clock.System.now().toEpochMilliseconds()
        database.conversationQueries.insertConversation(
            id = AI_REPORTS_CONVERSATION_ID,
            title = AI_REPORTS_TITLE,
            created_at = now,
            updated_at = now,
            is_archived = 0,
            persona_type = null
        )

        Conversation(
            id = AI_REPORTS_CONVERSATION_ID,
            title = AI_REPORTS_TITLE,
            createdAt = Clock.System.now(),
            updatedAt = Clock.System.now(),
            messages = emptyList(),
            participants = emptySet()
        )
    }
    
    /**
     * Generates a unique ID for a new conversation.
     */
    private fun generateConversationId(): String {
        val timestamp = Clock.System.now().toEpochMilliseconds()
        val random = Random.nextInt(0, 1000000)
        return "conv_${timestamp}_$random"
    }
}

/**
 * Extension function to convert database conversation to domain model.
 */
private fun org.example.mykmpapp.database.Conversation.toConversation(): Conversation {
    return Conversation(
        id = id,
        title = title,
        createdAt = kotlinx.datetime.Instant.fromEpochMilliseconds(created_at),
        updatedAt = kotlinx.datetime.Instant.fromEpochMilliseconds(updated_at),
        messages = emptyList(), // Messages will be loaded separately
        participants = emptySet(), // Participants will be loaded separately
        personaType = persona_type?.let {
            try {
                PersonaType.valueOf(it)
            } catch (e: IllegalArgumentException) {
                null  // Handle invalid persona types gracefully
            }
        }
    )
}