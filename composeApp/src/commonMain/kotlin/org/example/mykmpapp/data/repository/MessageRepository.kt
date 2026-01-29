package org.example.mykmpapp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import org.example.mykmpapp.data.model.Attachment
import org.example.mykmpapp.data.model.Message
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository class for managing message data operations.
 * 
 * Provides methods to create, read, update, and delete messages
 * using SQLDelight database operations with coroutines support.
 */
class MessageRepository(private val database: ChatDatabase) {
    
    /**
     * Observes all messages for a specific conversation as a Flow.
     * 
     * @param conversationId The conversation ID
     * @return Flow of list of messages ordered by timestamp
     */
    fun observeMessagesByConversationId(conversationId: String): Flow<List<Message>> {
        return database.messageQueries
            .selectMessagesByConversationId(conversationId)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { dbMessages ->
                dbMessages.map { it.toMessage() }
            }
    }
    
    /**
     * Gets a specific message by ID.
     * 
     * @param id The message ID
     * @return The message if found, null otherwise
     */
    suspend fun getMessageById(id: String): Message? = withContext(Dispatchers.Default) {
        database.messageQueries
            .selectMessageById(id)
            .executeAsOneOrNull()
            ?.toMessage()
    }
    
    /**
     * Inserts a new message into the database.
     * 
     * @param message The message to insert
     */
    suspend fun insertMessage(message: Message) = withContext(Dispatchers.Default) {
        database.messageQueries.insertMessage(
            id = message.id,
            conversation_id = message.conversationId,
            content = message.content,
            timestamp = message.timestamp.toEpochMilliseconds(),
            author_id = message.authorId,
            is_from_user = if (message.isFromUser) 1L else 0L,
            is_error = if (message.isError) 1L else 0L,
            is_typing = if (message.isTyping) 1L else 0L,
            attachment_file_name = message.attachment?.fileName,
            attachment_file_size = message.attachment?.fileSize,
            attachment_mime_type = message.attachment?.mimeType,
            attachment_file_path = message.attachment?.filePath
        )
    }
    
    /**
     * Updates the content of an existing message.
     * 
     * @param id The message ID
     * @param content The new content
     */
    suspend fun updateMessageContent(id: String, content: String) = withContext(Dispatchers.Default) {
        database.messageQueries.updateMessageContent(
            content = content,
            id = id
        )
    }
    
    /**
     * Deletes a specific message.
     * 
     * @param id The message ID
     */
    suspend fun deleteMessage(id: String) = withContext(Dispatchers.Default) {
        database.messageQueries.deleteMessage(id)
    }
    
    /**
     * Deletes all messages for a specific conversation.
     * 
     * @param conversationId The conversation ID
     */
    suspend fun deleteMessagesByConversationId(conversationId: String) = withContext(Dispatchers.Default) {
        database.messageQueries.deleteMessagesByConversationId(conversationId)
    }
    
    /**
     * Gets the last message in a conversation.
     * 
     * @param conversationId The conversation ID
     * @return The last message if found, null otherwise
     */
    suspend fun getLastMessage(conversationId: String): Message? = withContext(Dispatchers.Default) {
        database.messageQueries
            .selectLastMessageByConversationId(conversationId)
            .executeAsOneOrNull()
            ?.toMessage()
    }
    
    /**
     * Gets all messages for a specific conversation as a list.
     *
     * @param conversationId The conversation ID
     * @return List of messages ordered by timestamp
     */
    suspend fun getMessagesByConversationId(conversationId: String): List<Message> = withContext(Dispatchers.Default) {
        database.messageQueries
            .selectMessagesByConversationId(conversationId)
            .executeAsList()
            .map { it.toMessage() }
    }

    /**
     * Gets the count of messages in a conversation.
     *
     * @param conversationId The conversation ID
     * @return The number of messages
     */
    suspend fun getMessageCount(conversationId: String): Long = withContext(Dispatchers.Default) {
        database.messageQueries.countMessagesByConversationId(conversationId).executeAsOne()
    }

    /**
     * Gets the last N messages for a conversation (excluding typing indicators).
     * Messages are returned in chronological order (oldest first) for proper context.
     *
     * @param conversationId The conversation ID
     * @param limit Maximum number of messages to retrieve
     * @return List of messages ordered by timestamp (oldest first)
     */
    suspend fun getLastNMessages(conversationId: String, limit: Long): List<Message> = withContext(Dispatchers.Default) {
        database.messageQueries
            .selectLastNMessagesByConversationId(conversationId, limit)
            .executeAsList()
            .map { it.toMessage() }
            .reversed() // Reverse to get chronological order (oldest first)
    }
    
    /**
     * Removes all typing indicator messages for a conversation.
     * 
     * @param conversationId The conversation ID
     */
    suspend fun removeTypingIndicators(conversationId: String) = withContext(Dispatchers.Default) {
        database.messageQueries.removeTypingIndicators(conversationId)
    }
}

/**
 * Extension function to convert database message to domain model.
 */
private fun org.example.mykmpapp.database.Message.toMessage(): Message {
    val attachment = if (attachment_file_name != null && 
                        attachment_file_size != null && 
                        attachment_mime_type != null && 
                        attachment_file_path != null) {
        Attachment(
            fileName = attachment_file_name,
            fileSize = attachment_file_size,
            mimeType = attachment_mime_type,
            filePath = attachment_file_path
        )
    } else null
    
    return Message(
        id = id,
        conversationId = conversation_id,
        content = content,
        timestamp = Instant.fromEpochMilliseconds(timestamp),
        authorId = author_id,
        isFromUser = is_from_user == 1L,
        isError = is_error == 1L,
        isTyping = is_typing == 1L,
        attachment = attachment
    )
}