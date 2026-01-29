package org.example.mykmpapp.utils

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.example.mykmpapp.database.ChatDatabase

/**
 * Helper for creating test databases.
 * Provides in-memory SQLite database for fast, isolated tests.
 */
object DatabaseTestHelper {

    /**
     * Creates an in-memory database for testing.
     * Database is isolated and will be destroyed when driver is closed.
     *
     * Usage:
     * ```kotlin
     * @Test
     * fun `test database operation`() {
     *     val (driver, database) = DatabaseTestHelper.createInMemoryDatabase()
     *     try {
     *         // Your test code here
     *     } finally {
     *         driver.close()
     *     }
     * }
     * ```
     *
     * @return Pair of SqlDriver and ChatDatabase
     */
    fun createInMemoryDatabase(): Pair<SqlDriver, ChatDatabase> {
        val driver: SqlDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        ChatDatabase.Schema.create(driver)
        val database = ChatDatabase(driver)
        return Pair(driver, database)
    }

    /**
     * Creates a clean in-memory database and executes a test block.
     * Automatically closes the driver after the test.
     *
     * Usage:
     * ```kotlin
     * @Test
     * fun `test with auto cleanup`() = DatabaseTestHelper.withDatabase { database ->
     *     // Your test code here
     * }
     * ```
     */
    inline fun <T> withDatabase(block: (ChatDatabase) -> T): T {
        val (driver, database) = createInMemoryDatabase()
        return try {
            block(database)
        } finally {
            driver.close()
        }
    }

    /**
     * Populates database with test data for integration testing.
     *
     * @param database The database to populate
     * @return Map of entity type to created IDs
     */
    fun populateTestData(database: ChatDatabase): Map<String, List<String>> {
        val conversationIds = mutableListOf<String>()
        val messageIds = mutableListOf<String>()

        // Create test conversations
        repeat(3) { index ->
            val conversation = MockData.createTestConversation(
                id = "test-conv-$index",
                title = "Test Conversation $index"
            )
            database.conversationQueries.insertConversation(
                id = conversation.id,
                title = conversation.title,
                created_at = conversation.createdAt.toEpochMilliseconds(),
                updated_at = conversation.updatedAt.toEpochMilliseconds(),
                is_archived = 0L
            )
            conversationIds.add(conversation.id)

            // Add messages to each conversation
            val messages = MockData.createTestMessages(
                conversationId = conversation.id,
                count = 3
            )
            messages.forEach { message ->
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
                messageIds.add(message.id)
            }
        }

        return mapOf(
            "conversations" to conversationIds,
            "messages" to messageIds
        )
    }
}
