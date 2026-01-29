package org.example.mykmpapp.data.repository

import kotlinx.coroutines.test.runTest
import org.example.mykmpapp.utils.DatabaseTestHelper
import org.example.mykmpapp.utils.MockData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for ConversationRepository.
 *
 * This is an example test file demonstrating the testing structure.
 * Follow this pattern for other repository tests.
 */
class ConversationRepositoryTest {

    @Test
    fun `createConversation inserts into database`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val repository = ConversationRepository(database)

            // When
            val conversation = repository.createConversation("Test Title")

            // Then
            assertNotNull(conversation.id)
            assertEquals("Test Title", conversation.title)

            // Verify it's in the database
            val retrieved = repository.getConversationById(conversation.id)
            assertEquals(conversation.id, retrieved?.id)
            assertEquals("Test Title", retrieved?.title)
        }
    }

    @Test
    fun `getConversationById returns null for non-existent conversation`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val repository = ConversationRepository(database)

            // When
            val result = repository.getConversationById("non-existent-id")

            // Then
            assertNull(result)
        }
    }

    @Test
    fun `updateConversationTitle updates existing conversation`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val repository = ConversationRepository(database)
            val conversation = repository.createConversation("Original Title")

            // When
            repository.updateConversationTitle(conversation.id, "Updated Title")

            // Then
            val updated = repository.getConversationById(conversation.id)
            assertEquals("Updated Title", updated?.title)
        }
    }

    @Test
    fun `deleteConversation removes conversation from database`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val repository = ConversationRepository(database)
            val conversation = repository.createConversation("Test")

            // When
            repository.deleteConversation(conversation.id)

            // Then
            val result = repository.getConversationById(conversation.id)
            assertNull(result)
        }
    }

    @Test
    fun `deleteConversation cascades to messages`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val conversationRepo = ConversationRepository(database)
            val messageRepo = MessageRepository(database)

            val conversation = conversationRepo.createConversation("Test")
            val message = messageRepo.insertMessage(
                MockData.createTestUserMessage(conversationId = conversation.id)
            )

            // Verify message exists
            val messagesBefore = messageRepo.getMessagesByConversationId(conversation.id)
            assertEquals(1, messagesBefore.size)

            // When
            conversationRepo.deleteConversation(conversation.id)

            // Then - messages should also be deleted (cascade)
            val messagesAfter = messageRepo.getMessagesByConversationId(conversation.id)
            assertTrue(messagesAfter.isEmpty())
        }
    }

    @Test
    fun `archiveConversation removes conversation from active list`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val repository = ConversationRepository(database)
            val conversation = repository.createConversation("Test")

            // Verify it's in the count
            assertEquals(1, repository.getConversationCount())

            // When
            repository.archiveConversation(conversation.id)

            // Then - archived conversations don't appear in count
            assertEquals(0, repository.getConversationCount())
        }
    }

    @Test
    fun `getConversationCount returns correct count`() = runTest {
        DatabaseTestHelper.withDatabase { database ->
            // Given
            val repository = ConversationRepository(database)
            repository.createConversation("Conv 1")
            repository.createConversation("Conv 2")

            // When
            val count = repository.getConversationCount()

            // Then
            assertEquals(2, count)
        }
    }
}
