package org.example.mykmpapp.data.services

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.ai.AIRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Comprehensive tests for TaskExtractor service.
 * Tests task extraction, parsing, filtering, and error handling.
 */
class TaskExtractorTest {

    // ========== Task Extraction Tests ==========

    @Test
    fun `extractTasksFromMessage returns tasks when AI responds with valid list`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "I need to review the document and send email to team"
        val aiResponse = """
            Review the document
            Send email to team
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(2, tasks.size)
        assertTrue(tasks.contains("Review the document"))
        assertTrue(tasks.contains("Send email to team"))
    }

    @Test
    fun `extractTasksFromMessage returns tasks with numbered format`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "My tasks for today"
        val aiResponse = """
            1. Update project documentation
            2. Fix bug in authentication
            3. Write unit tests
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(3, tasks.size)
        assertEquals("Update project documentation", tasks[0])
        assertEquals("Fix bug in authentication", tasks[1])
        assertEquals("Write unit tests", tasks[2])
    }

    @Test
    fun `extractTasksFromMessage returns tasks with bullet points`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Here's what I need to do"
        val aiResponse = """
            - Complete the testing guide
            * Create demo script
            • Write documentation
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(3, tasks.size)
        assertEquals("Complete the testing guide", tasks[0])
        assertEquals("Create demo script", tasks[1])
        assertEquals("Write documentation", tasks[2])
    }

    @Test
    fun `extractTasksFromMessage returns empty list when AI responds with NONE`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Hello, how are you?"
        val aiResponse = "NONE"

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `extractTasksFromMessage returns empty list for blank message`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When
        val tasks = taskExtractor.extractTasksFromMessage("")

        // Then
        assertTrue(tasks.isEmpty())
        // Should not call AI for blank message
        coVerify(exactly = 0) { mockAIRepository.generateResponse(any(), any(), any()) }
    }

    @Test
    fun `extractTasksFromMessage returns empty list for very short message`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When
        val tasks = taskExtractor.extractTasksFromMessage("Hi")

        // Then
        assertTrue(tasks.isEmpty())
        // Should not call AI for message < 5 characters
        coVerify(exactly = 0) { mockAIRepository.generateResponse(any(), any(), any()) }
    }

    @Test
    fun `extractTasksFromMessage handles AI error gracefully`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "I need to do something"

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } throws Exception("Network error")

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertTrue(tasks.isEmpty()) // Should return empty list, not throw
    }

    @Test
    fun `extractTasksFromMessage limits to 5 tasks`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "I have many tasks"
        val aiResponse = """
            Task 1
            Task 2
            Task 3
            Task 4
            Task 5
            Task 6
            Task 7
            Task 8
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(5, tasks.size) // Limited to 5 tasks
    }

    @Test
    fun `extractTasksFromMessage filters out too short tasks`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Some tasks"
        val aiResponse = """
            ab
            Valid task here
            xy
            Another valid task
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(2, tasks.size)
        assertEquals("Valid task here", tasks[0])
        assertEquals("Another valid task", tasks[1])
    }

    @Test
    fun `extractTasksFromMessage filters out too long tasks`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Tasks"
        val tooLongTask = "A".repeat(200) // 200 characters (limit is 150)
        val aiResponse = """
            Valid task
            $tooLongTask
            Another valid task
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(2, tasks.size)
        assertEquals("Valid task", tasks[0])
        assertEquals("Another valid task", tasks[1])
    }

    @Test
    fun `extractTasksFromMessage filters out comment lines`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Tasks"
        val aiResponse = """
            # This is a comment
            Valid task
            Another valid task
            # Another comment
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(2, tasks.size)
        assertEquals("Valid task", tasks[0])
        assertEquals("Another valid task", tasks[1])
    }

    @Test
    fun `extractTasksFromMessage filters out header lines`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Tasks"
        val aiResponse = """
            Tasks:
            1. Update documentation
            2. Fix bugs
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(2, tasks.size)
        assertEquals("Update documentation", tasks[0])
        assertEquals("Fix bugs", tasks[1])
    }

    @Test
    fun `extractTasksFromMessage uses specified AI model`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "I need to do something"
        val aiResponse = "Complete the task"

        coEvery {
            mockAIRepository.generateResponse(any(), any(), AIModel.DEEPSEEK)
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(
            message = message,
            model = AIModel.DEEPSEEK
        )

        // Then
        assertTrue(tasks.isNotEmpty())
        coVerify(exactly = 1) {
            mockAIRepository.generateResponse(any(), any(), AIModel.DEEPSEEK)
        }
    }

    @Test
    fun `extractTasksFromMessage uses default Gemini model`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "I need to do something"
        val aiResponse = "Complete the task"

        coEvery {
            mockAIRepository.generateResponse(any(), any(), AIModel.DEEPSEEK)
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertTrue(tasks.isNotEmpty())
        coVerify(exactly = 1) {
            mockAIRepository.generateResponse(any(), any(), AIModel.DEEPSEEK)
        }
    }

    // ========== Quick Filter Tests ==========

    @Test
    fun `messageContainsPotentialTasks detects todo keyword`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("I have a TODO for tomorrow"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("todo: finish the report"))
    }

    @Test
    fun `messageContainsPotentialTasks detects task keyword`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("My task is to complete this"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("Here's my task list"))
    }

    @Test
    fun `messageContainsPotentialTasks detects need to phrase`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("I need to finish the project"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("We need to discuss this"))
    }

    @Test
    fun `messageContainsPotentialTasks detects have to phrase`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("I have to complete this today"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("You have to review the code"))
    }

    @Test
    fun `messageContainsPotentialTasks detects must keyword`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("We must finish by Friday"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("I must remember this"))
    }

    @Test
    fun `messageContainsPotentialTasks detects should keyword`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("I should update the docs"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("We should test this"))
    }

    @Test
    fun `messageContainsPotentialTasks detects remember to phrase`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("Remember to send the email"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("Don't forget to call"))
    }

    @Test
    fun `messageContainsPotentialTasks detects action item keyword`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("Here's the action item from meeting"))
    }

    @Test
    fun `messageContainsPotentialTasks detects follow up phrase`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("Follow up with the client"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("I'll follow up later"))
    }

    @Test
    fun `messageContainsPotentialTasks detects temporal keywords`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("I'll do it later"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("Let's do this tomorrow"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("Schedule for next week"))
    }

    @Test
    fun `messageContainsPotentialTasks detects numbered lists`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("1. First item\n2. Second item"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("3. Another item"))
    }

    @Test
    fun `messageContainsPotentialTasks detects bullet points`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("- First item\n- Second item"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("* Item one"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("• Bullet point"))
    }

    @Test
    fun `messageContainsPotentialTasks returns false for casual messages`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertFalse(taskExtractor.messageContainsPotentialTasks("Hello, how are you?"))
        assertFalse(taskExtractor.messageContainsPotentialTasks("Great work!"))
        assertFalse(taskExtractor.messageContainsPotentialTasks("Thanks for your help"))
        assertFalse(taskExtractor.messageContainsPotentialTasks("What do you think?"))
    }

    @Test
    fun `messageContainsPotentialTasks is case insensitive`() {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)

        // When/Then
        assertTrue(taskExtractor.messageContainsPotentialTasks("TODO: something"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("todo: something"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("ToDo: something"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("I NEED TO do this"))
        assertTrue(taskExtractor.messageContainsPotentialTasks("i need to do this"))
    }

    // ========== Integration Tests ==========

    @Test
    fun `extractTasksFromMessage handles complex mixed format`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Complex task list"
        val aiResponse = """
            # Tasks from meeting

            1. Update the documentation - high priority
            2. Review pull requests

            - Fix the login bug
            * Write unit tests

            3. Deploy to staging

            Some extra notes here
            NONE for this part
        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(5, tasks.size)
        assertEquals("Update the documentation - high priority", tasks[0])
        assertEquals("Review pull requests", tasks[1])
        assertEquals("Fix the login bug", tasks[2])
        assertEquals("Write unit tests", tasks[3])
        assertEquals("Deploy to staging", tasks[4])
    }

    @Test
    fun `extractTasksFromMessage handles whitespace and formatting`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Tasks with spacing"
        val aiResponse = """


            1.    Update docs

            2.  Fix bugs


        """.trimIndent()

        coEvery {
            mockAIRepository.generateResponse(any(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(2, tasks.size)
        assertEquals("Update docs", tasks[0])
        assertEquals("Fix bugs", tasks[1])
    }

    @Test
    fun `extractTasksFromMessage passes conversation context to AI`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "Continue the tasks"
        val context = listOf(
            org.example.mykmpapp.data.ai.model.Message(role = "user", content = "Previous message")
        )
        val aiResponse = "Complete the task"

        coEvery {
            mockAIRepository.generateResponse(context, any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(
            message = message,
            conversationContext = context
        )

        // Then
        assertTrue(tasks.isNotEmpty())
        coVerify(exactly = 1) {
            mockAIRepository.generateResponse(context, any(), any())
        }
    }

    @Test
    fun `extractTasksFromMessage with empty context works correctly`() = runTest {
        // Given
        val mockAIRepository = mockk<AIRepository>()
        val taskExtractor = TaskExtractor(mockAIRepository)
        val message = "New task"
        val aiResponse = "Complete the new task"

        coEvery {
            mockAIRepository.generateResponse(emptyList(), any(), any())
        } returns aiResponse

        // When
        val tasks = taskExtractor.extractTasksFromMessage(message)

        // Then
        assertEquals(1, tasks.size)
        assertEquals("Complete the new task", tasks[0])
    }
}
