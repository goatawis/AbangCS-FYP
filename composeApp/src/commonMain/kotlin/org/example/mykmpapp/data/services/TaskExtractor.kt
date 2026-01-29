package org.example.mykmpapp.data.services

import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.ai.AIRepository
import org.example.mykmpapp.data.ai.model.Message

/**
 * Service responsible for extracting actionable tasks from conversation messages
 * using AI to identify action items, TODO items, and commitments.
 */
class TaskExtractor(
    private val aiRepository: AIRepository
) {

    /**
     * Extracts tasks from a user message using AI.
     *
     * @param message The message content to analyze
     * @param conversationContext Previous messages for context (optional)
     * @param model The AI model to use for extraction
     * @return List of extracted task titles, or empty list if no tasks found
     */
    suspend fun extractTasksFromMessage(
        message: String,
        conversationContext: List<Message> = emptyList(),
        model: AIModel = AIModel.DEEPSEEK
    ): List<String> {
        if (message.isBlank() || message.length < 5) {
            return emptyList()
        }

        return try {
            val prompt = buildTaskExtractionPrompt(message)
            val response = aiRepository.generateResponse(conversationContext, prompt, model)

            parseTasksFromResponse(response)
        } catch (e: Exception) {
            // Silently fail - don't disrupt the main conversation flow
            emptyList()
        }
    }

    /**
     * Builds the AI prompt for task extraction.
     */
    private fun buildTaskExtractionPrompt(message: String): String {
        return """
            Analyze this message and extract any actionable tasks, TODO items, or commitments.

            Message: "$message"

            Rules:
            - Only extract clear, actionable tasks
            - Each task should be a single, specific action
            - Ignore questions, statements, or non-actionable items
            - Return one task per line
            - Keep tasks concise (under 100 characters)
            - If no tasks found, return "NONE"

            Example format:
            Review project documentation
            Send email to team
            Update database schema

            Tasks:
        """.trimIndent()
    }

    /**
     * Parses the AI response into a list of task titles.
     */
    private fun parseTasksFromResponse(response: String): List<String> {
        if (response.trim().equals("NONE", ignoreCase = true)) {
            return emptyList()
        }

        return response
            .lines()
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                !line.startsWith("#") &&
                !line.contains("Tasks:", ignoreCase = true) &&
                !line.contains("NONE", ignoreCase = true) &&
                line.length >= 3 &&
                line.length <= 150
            }
            .map { line ->
                // Remove bullet points and numbering
                line
                    .removePrefix("-")
                    .removePrefix("*")
                    .removePrefix("•")
                    .replaceFirst(Regex("^\\d+\\.\\s*"), "")
                    .trim()
            }
            .filter { it.isNotBlank() }
            .take(5) // Limit to 5 tasks per message
    }

    /**
     * Checks if a message is likely to contain tasks without calling AI.
     * Used for quick filtering before making expensive AI calls.
     */
    fun messageContainsPotentialTasks(message: String): Boolean {
        val lowerCase = message.lowercase()

        // Check for task keywords
        val taskKeywords = listOf(
            "todo", "task", "need to", "have to", "must",
            "should", "remember to", "don't forget", "action item",
            "follow up", "later", "tomorrow", "next week"
        )

        return taskKeywords.any { keyword -> lowerCase.contains(keyword) } ||
               message.contains(Regex("\\d+\\.\\s+")) || // Numbered lists
               message.contains(Regex("[-*•]\\s+")) // Bullet points
    }
}
