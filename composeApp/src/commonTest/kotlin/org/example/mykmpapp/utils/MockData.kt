package org.example.mykmpapp.utils

import kotlinx.datetime.Clock
import org.example.mykmpapp.data.model.Conversation
import org.example.mykmpapp.data.model.Message
import org.example.mykmpapp.data.model.Task
import org.example.mykmpapp.data.model.automation.ReportType
import org.example.mykmpapp.data.model.automation.ScheduledReport
import org.example.mykmpapp.data.model.automation.Schedule
import org.example.mykmpapp.data.model.automation.Frequency
import org.example.mykmpapp.data.model.automation.GeneratedReport
import org.example.mykmpapp.data.model.automation.ReportMetadata

/**
 * Mock data factory for creating test objects.
 * Provides consistent test data across all tests.
 */
object MockData {

    /**
     * Creates a test conversation with default or custom values.
     */
    fun createTestConversation(
        id: String = "test-conv-${Clock.System.now().toEpochMilliseconds()}",
        title: String = "Test Conversation"
    ) = Conversation(
        id = id,
        title = title,
        createdAt = Clock.System.now(),
        updatedAt = Clock.System.now(),
        messages = emptyList(),
        participants = emptySet()
    )

    /**
     * Creates a test user message.
     */
    fun createTestUserMessage(
        id: String = "test-msg-${Clock.System.now().toEpochMilliseconds()}",
        conversationId: String = "test-conv-1",
        content: String = "Test user message"
    ) = Message.createUserMessage(
        content = content,
        conversationId = conversationId
    ).copy(id = id)

    /**
     * Creates a test AI message.
     */
    fun createTestAiMessage(
        id: String = "test-msg-ai-${Clock.System.now().toEpochMilliseconds()}",
        conversationId: String = "test-conv-1",
        content: String = "Test AI response"
    ) = Message.createAiMessage(
        content = content,
        conversationId = conversationId
    ).copy(id = id)

    /**
     * Creates a typing indicator message.
     */
    fun createTypingIndicator(
        conversationId: String = "test-conv-1"
    ) = Message.createTypingIndicator(conversationId)

    /**
     * Creates an error message.
     */
    fun createErrorMessage(
        conversationId: String = "test-conv-1",
        errorText: String = "Test error"
    ) = Message(
        id = "error-msg-${Clock.System.now().toEpochMilliseconds()}",
        conversationId = conversationId,
        content = "Error: $errorText",
        timestamp = Clock.System.now(),
        authorId = "system",
        isFromUser = false,
        isError = true,
        isTyping = false,
        attachment = null
    )

    /**
     * Creates a test task.
     */
    fun createTestTask(
        id: String = "test-task-${Clock.System.now().toEpochMilliseconds()}",
        title: String = "Test Task",
        conversationId: String = "test-conv-1",
        messageId: String = "test-msg-1",
        completed: Boolean = false,
        autoExtracted: Boolean = true
    ) = Task(
        id = id,
        title = title,
        completed = completed,
        createdAtMillis = Clock.System.now().toEpochMilliseconds(),
        sourceConversationId = conversationId,
        sourceMessageId = messageId,
        autoExtracted = autoExtracted
    )

    /**
     * Creates a test scheduled report.
     */
    fun createTestScheduledReport(
        id: String = "test-report-${Clock.System.now().toEpochMilliseconds()}",
        name: String = "Test Daily Report",
        type: ReportType = ReportType.DAILY_SUMMARY,
        frequency: Frequency = Frequency.DAILY,
        enabled: Boolean = true
    ) = ScheduledReport(
        id = id,
        name = name,
        type = type,
        schedule = Schedule(
            frequency = frequency,
            time = "09:00",
            daysOfWeek = if (frequency == Frequency.WEEKLY) listOf(1, 3, 5) else null
        ),
        enabled = enabled,
        notifyOnCompletion = true,
        lastRun = null,
        nextRun = Clock.System.now().toEpochMilliseconds() + 86400000, // +1 day
        createdAt = Clock.System.now().toEpochMilliseconds()
    )

    /**
     * Creates a test generated report.
     */
    fun createTestGeneratedReport(
        id: String = "test-gen-report-${Clock.System.now().toEpochMilliseconds()}",
        reportType: ReportType = ReportType.DAILY_SUMMARY,
        title: String = "Daily Summary - Test",
        content: String = "Test report content"
    ) = GeneratedReport(
        id = id,
        reportType = reportType,
        title = title,
        content = content,
        generatedAt = Clock.System.now().toEpochMilliseconds(),
        conversationIds = listOf("conv-1", "conv-2"),
        metadata = ReportMetadata(
            messageCount = 10,
            conversationCount = 2,
            taskCount = 5,
            topTopics = listOf("Development", "Testing"),
            timeRangeStart = Clock.System.now().toEpochMilliseconds() - 86400000,
            timeRangeEnd = Clock.System.now().toEpochMilliseconds()
        )
    )

    /**
     * Creates a list of test conversations.
     */
    fun createTestConversations(count: Int = 3): List<Conversation> {
        return List(count) { index ->
            createTestConversation(
                id = "test-conv-$index",
                title = "Test Conversation $index"
            )
        }
    }

    /**
     * Creates a list of test messages for a conversation.
     */
    fun createTestMessages(
        conversationId: String,
        count: Int = 5,
        alternateUserAi: Boolean = true
    ): List<Message> {
        return List(count) { index ->
            if (alternateUserAi && index % 2 == 0) {
                createTestUserMessage(
                    id = "test-msg-$index",
                    conversationId = conversationId,
                    content = "User message $index"
                )
            } else {
                createTestAiMessage(
                    id = "test-msg-$index",
                    conversationId = conversationId,
                    content = "AI response $index"
                )
            }
        }
    }
}
