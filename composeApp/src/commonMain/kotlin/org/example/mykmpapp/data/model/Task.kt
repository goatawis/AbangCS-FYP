package org.example.mykmpapp.data.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.Clock

@Immutable
data class Task(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val createdAtMillis: Long = Clock.System.now().toEpochMilliseconds(),
    val sourceConversationId: String? = null,
    val sourceMessageId: String? = null,
    val autoExtracted: Boolean = false
) {
    companion object {
        fun create(title: String): Task = Task(
            id = Clock.System.now().toEpochMilliseconds().toString(),
            title = title
        )

        fun createAutoExtracted(
            title: String,
            conversationId: String,
            messageId: String
        ): Task = Task(
            id = Clock.System.now().toEpochMilliseconds().toString(),
            title = title,
            sourceConversationId = conversationId,
            sourceMessageId = messageId,
            autoExtracted = true
        )
    }
}
