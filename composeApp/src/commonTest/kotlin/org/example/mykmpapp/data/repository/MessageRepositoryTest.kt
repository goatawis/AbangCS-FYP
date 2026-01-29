package org.example.mykmpapp.data.repository

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.example.mykmpapp.data.model.Attachment
import org.example.mykmpapp.data.model.Message
import org.example.mykmpapp.utils.DatabaseTestHelper
import org.example.mykmpapp.utils.MockData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * Comprehensive tests for MessageRepository.
 * Tests all CRUD operations, Flow emissions, and edge cases.
 */
class MessageRepositoryTest {

    // ========== Insert Message Tests ==========

    @Test
    fun `insertMessage stores message in database`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test Conv")
            val message = MockData.createTestUserMessage(
                conversationId = conversation.id,
                content = "Test message content"
            )

            // When
            messageRepo.insertMessage(message)

            // Then
            val retrieved = messageRepo.getMessageById(message.id)
            assertNotNull(retrieved)
            assertEquals(message.id, retrieved.id)
            assertEquals(message.content, retrieved.content)
            assertEquals(message.conversationId, retrieved.conversationId)
            assertEquals(message.isFromUser, retrieved.isFromUser)
        }
    }

    @Test
    fun `insertMessage stores user message correctly`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val userMessage = Message(
                id = "msg-1",
                conversationId = conversation.id,
                content = "User message",
                timestamp = Clock.System.now(),
                authorId = "user-1",
                isFromUser = true,
                isError = false,
                isTyping = false,
                attachment = null
            )

            // When
            messageRepo.insertMessage(userMessage)

            // Then
            val retrieved = messageRepo.getMessageById("msg-1")
            assertNotNull(retrieved)
            assertTrue(retrieved.isFromUser)
            assertEquals("User message", retrieved.content)
        }
    }

    @Test
    fun `insertMessage stores AI message correctly`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val aiMessage = MockData.createTestAiMessage(
                conversationId = conversation.id,
                content = "AI response"
            )

            // When
            messageRepo.insertMessage(aiMessage)

            // Then
            val retrieved = messageRepo.getMessageById(aiMessage.id)
            assertNotNull(retrieved)
            assertTrue(!retrieved.isFromUser) // AI message
            assertEquals("AI response", retrieved.content)
        }
    }

    @Test
    fun `insertMessage stores message with attachment`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val attachment = Attachment(
                fileName = "document.pdf",
                fileSize = 1024000L,
                mimeType = "application/pdf",
                filePath = "/path/to/document.pdf"
            )
            val message = Message(
                id = "msg-attach-1",
                conversationId = conversation.id,
                content = "Here's the document",
                timestamp = Clock.System.now(),
                authorId = "user-1",
                isFromUser = true,
                isError = false,
                isTyping = false,
                attachment = attachment
            )

            // When
            messageRepo.insertMessage(message)

            // Then
            val retrieved = messageRepo.getMessageById("msg-attach-1")
            assertNotNull(retrieved)
            assertNotNull(retrieved.attachment)
            assertEquals("document.pdf", retrieved.attachment?.fileName)
            assertEquals(1024000L, retrieved.attachment?.fileSize)
            assertEquals("application/pdf", retrieved.attachment?.mimeType)
            assertEquals("/path/to/document.pdf", retrieved.attachment?.filePath)
        }
    }

    @Test
    fun `insertMessage stores typing indicator`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val typingMessage = MockData.createTypingIndicator(conversation.id)

            // When
            messageRepo.insertMessage(typingMessage)

            // Then
            val retrieved = messageRepo.getMessageById(typingMessage.id)
            assertNotNull(retrieved)
            assertTrue(retrieved.isTyping)
        }
    }

    @Test
    fun `insertMessage stores error message`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val errorMessage = MockData.createErrorMessage(
                conversationId = conversation.id,
                errorText = "Network error occurred"
            )

            // When
            messageRepo.insertMessage(errorMessage)

            // Then
            val retrieved = messageRepo.getMessageById(errorMessage.id)
            assertNotNull(retrieved)
            assertTrue(retrieved.isError)
            assertTrue(retrieved.content.contains("Network error"))
        }
    }

    // ========== Get Messages Tests ==========

    @Test
    fun `getMessageById returns null for non-existent message`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val messageRepo = MessageRepository(database)

            // When
            val result = messageRepo.getMessageById("non-existent-id")

            // Then
            assertNull(result)
        }
    }

    @Test
    fun `getMessagesByConversationId returns all messages in order`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            val msg1 = Message(
                id = "msg-1",
                conversationId = conversation.id,
                content = "First message",
                timestamp = Instant.fromEpochMilliseconds(1000),
                authorId = "user-1",
                isFromUser = true,
                isError = false,
                isTyping = false,
                attachment = null
            )
            val msg2 = Message(
                id = "msg-2",
                conversationId = conversation.id,
                content = "Second message",
                timestamp = Instant.fromEpochMilliseconds(2000),
                authorId = "ai",
                isFromUser = false,
                isError = false,
                isTyping = false,
                attachment = null
            )
            val msg3 = Message(
                id = "msg-3",
                conversationId = conversation.id,
                content = "Third message",
                timestamp = Instant.fromEpochMilliseconds(3000),
                authorId = "user-1",
                isFromUser = true,
                isError = false,
                isTyping = false,
                attachment = null
            )

            messageRepo.insertMessage(msg1)
            messageRepo.insertMessage(msg2)
            messageRepo.insertMessage(msg3)

            // When
            val messages = messageRepo.getMessagesByConversationId(conversation.id)

            // Then
            assertEquals(3, messages.size)
            assertEquals("msg-1", messages[0].id) // Ordered by timestamp
            assertEquals("msg-2", messages[1].id)
            assertEquals("msg-3", messages[2].id)
        }
    }

    @Test
    fun `getMessagesByConversationId returns empty list for conversation with no messages`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Empty Conv")

            // When
            val messages = messageRepo.getMessagesByConversationId(conversation.id)

            // Then
            assertTrue(messages.isEmpty())
        }
    }

    @Test
    fun `getLastMessage returns most recent message`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            val msg1 = Message(
                id = "msg-1",
                conversationId = conversation.id,
                content = "First",
                timestamp = Instant.fromEpochMilliseconds(1000),
                authorId = "user",
                isFromUser = true,
                isError = false,
                isTyping = false,
                attachment = null
            )
            val msg2 = Message(
                id = "msg-2",
                conversationId = conversation.id,
                content = "Last message",
                timestamp = Instant.fromEpochMilliseconds(3000),
                authorId = "ai",
                isFromUser = false,
                isError = false,
                isTyping = false,
                attachment = null
            )

            messageRepo.insertMessage(msg1)
            messageRepo.insertMessage(msg2)

            // When
            val lastMessage = messageRepo.getLastMessage(conversation.id)

            // Then
            assertNotNull(lastMessage)
            assertEquals("msg-2", lastMessage.id)
            assertEquals("Last message", lastMessage.content)
        }
    }

    @Test
    fun `getLastMessage returns null for empty conversation`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Empty")

            // When
            val lastMessage = messageRepo.getLastMessage(conversation.id)

            // Then
            assertNull(lastMessage)
        }
    }

    @Test
    fun `getMessageCount returns correct count`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            val messages = MockData.createTestMessages(conversation.id, count = 5)
            messages.forEach { messageRepo.insertMessage(it) }

            // When
            val count = messageRepo.getMessageCount(conversation.id)

            // Then
            assertEquals(5, count)
        }
    }

    @Test
    fun `getMessageCount returns zero for empty conversation`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Empty")

            // When
            val count = messageRepo.getMessageCount(conversation.id)

            // Then
            assertEquals(0, count)
        }
    }

    // ========== Update Message Tests ==========

    @Test
    fun `updateMessageContent changes message content`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val message = MockData.createTestUserMessage(
                conversationId = conversation.id,
                content = "Original content"
            )
            messageRepo.insertMessage(message)

            // When
            messageRepo.updateMessageContent(message.id, "Updated content")

            // Then
            val updated = messageRepo.getMessageById(message.id)
            assertNotNull(updated)
            assertEquals("Updated content", updated.content)
        }
    }

    // ========== Delete Message Tests ==========

    @Test
    fun `deleteMessage removes message from database`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val message = MockData.createTestUserMessage(conversationId = conversation.id)
            messageRepo.insertMessage(message)

            // Verify it exists
            assertNotNull(messageRepo.getMessageById(message.id))

            // When
            messageRepo.deleteMessage(message.id)

            // Then
            assertNull(messageRepo.getMessageById(message.id))
        }
    }

    @Test
    fun `deleteMessagesByConversationId removes all messages for conversation`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            val messages = MockData.createTestMessages(conversation.id, count = 5)
            messages.forEach { messageRepo.insertMessage(it) }

            // Verify messages exist
            assertEquals(5, messageRepo.getMessageCount(conversation.id))

            // When
            messageRepo.deleteMessagesByConversationId(conversation.id)

            // Then
            assertEquals(0, messageRepo.getMessageCount(conversation.id))
        }
    }

    @Test
    fun `deleteMessagesByConversationId does not affect other conversations`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conv1 = conversationRepo.createConversation("Conv 1")
            val conv2 = conversationRepo.createConversation("Conv 2")

            MockData.createTestMessages(conv1.id, count = 3).forEach { messageRepo.insertMessage(it) }
            MockData.createTestMessages(conv2.id, count = 3).forEach { messageRepo.insertMessage(it) }

            // When
            messageRepo.deleteMessagesByConversationId(conv1.id)

            // Then
            assertEquals(0, messageRepo.getMessageCount(conv1.id))
            assertEquals(3, messageRepo.getMessageCount(conv2.id)) // Conv2 unaffected
        }
    }

    // ========== Typing Indicators Tests ==========

    @Test
    fun `removeTypingIndicators removes only typing messages`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            // Insert normal messages
            val normalMsg = MockData.createTestUserMessage(
                conversationId = conversation.id,
                content = "Normal message"
            )
            messageRepo.insertMessage(normalMsg)

            // Insert typing indicators
            val typing1 = MockData.createTypingIndicator(conversation.id)
            val typing2 = MockData.createTypingIndicator(conversation.id).copy(id = "typing-2")
            messageRepo.insertMessage(typing1)
            messageRepo.insertMessage(typing2)

            // Verify all exist
            assertEquals(3, messageRepo.getMessageCount(conversation.id))

            // When
            messageRepo.removeTypingIndicators(conversation.id)

            // Then
            val remaining = messageRepo.getMessagesByConversationId(conversation.id)
            assertEquals(1, remaining.size)
            assertEquals(normalMsg.id, remaining[0].id)
            assertTrue(!remaining[0].isTyping)
        }
    }

    // ========== Flow Observation Tests ==========

    @Test
    fun `observeMessagesByConversationId emits updates when messages are added`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            // When/Then
            messageRepo.observeMessagesByConversationId(conversation.id).test(timeout = 5.seconds) {
                // Initial emission (empty list)
                val initial = awaitItem()
                assertTrue(initial.isEmpty())

                // Add first message
                val msg1 = MockData.createTestUserMessage(
                    id = "msg-1",
                    conversationId = conversation.id
                )
                messageRepo.insertMessage(msg1)

                // Should emit list with one message
                val afterFirst = awaitItem()
                assertEquals(1, afterFirst.size)
                assertEquals("msg-1", afterFirst[0].id)

                // Add second message
                val msg2 = MockData.createTestAiMessage(
                    id = "msg-2",
                    conversationId = conversation.id
                )
                messageRepo.insertMessage(msg2)

                // Should emit list with two messages
                val afterSecond = awaitItem()
                assertEquals(2, afterSecond.size)

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun `observeMessagesByConversationId emits updates when message is deleted`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")

            val msg1 = MockData.createTestUserMessage(
                id = "msg-1",
                conversationId = conversation.id
            )
            messageRepo.insertMessage(msg1)

            // When/Then
            messageRepo.observeMessagesByConversationId(conversation.id).test(timeout = 5.seconds) {
                // Initial emission with one message
                val initial = awaitItem()
                assertEquals(1, initial.size)

                // Delete the message
                messageRepo.deleteMessage(msg1.id)

                // Should emit empty list
                val afterDelete = awaitItem()
                assertTrue(afterDelete.isEmpty())

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    // ========== Edge Cases and Integration Tests ==========

    @Test
    fun `messages persist timestamp correctly`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val specificTime = Instant.fromEpochMilliseconds(1609459200000) // 2021-01-01 00:00:00 UTC
            val message = Message(
                id = "msg-time",
                conversationId = conversation.id,
                content = "Timed message",
                timestamp = specificTime,
                authorId = "user",
                isFromUser = true,
                isError = false,
                isTyping = false,
                attachment = null
            )

            // When
            messageRepo.insertMessage(message)

            // Then
            val retrieved = messageRepo.getMessageById("msg-time")
            assertNotNull(retrieved)
            assertEquals(specificTime.toEpochMilliseconds(), retrieved.timestamp.toEpochMilliseconds())
        }
    }

    @Test
    fun `can store messages with very long content`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val longContent = "A".repeat(10000) // 10,000 character message
            val message = MockData.createTestUserMessage(
                conversationId = conversation.id,
                content = longContent
            )

            // When
            messageRepo.insertMessage(message)

            // Then
            val retrieved = messageRepo.getMessageById(message.id)
            assertNotNull(retrieved)
            assertEquals(10000, retrieved.content.length)
        }
    }

    @Test
    fun `can store messages with special characters`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conversation = conversationRepo.createConversation("Test")
            val specialContent = "Hello! 你好 🎉 Здравствуй مرحبا \"quotes\" 'apostrophes' <tags>"
            val message = MockData.createTestUserMessage(
                conversationId = conversation.id,
                content = specialContent
            )

            // When
            messageRepo.insertMessage(message)

            // Then
            val retrieved = messageRepo.getMessageById(message.id)
            assertNotNull(retrieved)
            assertEquals(specialContent, retrieved.content)
        }
    }

    @Test
    fun `multiple conversations maintain separate message lists`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)
            val conv1 = conversationRepo.createConversation("Conv 1")
            val conv2 = conversationRepo.createConversation("Conv 2")

            val conv1Messages = MockData.createTestMessages(conv1.id, count = 3)
            val conv2Messages = MockData.createTestMessages(conv2.id, count = 5)

            conv1Messages.forEach { messageRepo.insertMessage(it) }
            conv2Messages.forEach { messageRepo.insertMessage(it) }

            // When
            val conv1Retrieved = messageRepo.getMessagesByConversationId(conv1.id)
            val conv2Retrieved = messageRepo.getMessagesByConversationId(conv2.id)

            // Then
            assertEquals(3, conv1Retrieved.size)
            assertEquals(5, conv2Retrieved.size)
            // Verify no cross-contamination
            assertTrue(conv1Retrieved.all { it.conversationId == conv1.id })
            assertTrue(conv2Retrieved.all { it.conversationId == conv2.id })
        }
    }
}
