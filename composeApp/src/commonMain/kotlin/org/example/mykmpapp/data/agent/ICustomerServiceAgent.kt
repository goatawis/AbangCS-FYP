package org.example.mykmpapp.data.agent

import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.model.ecommerce.EcommerceCustomer

/**
 * Interface for customer service agents.
 * Provides a common contract for both legacy and Koog-based implementations.
 */
interface ICustomerServiceAgent {
    /**
     * Check if customer is identified.
     */
    val isCustomerIdentified: Boolean

    /**
     * Get current customer name.
     */
    val customerName: String?

    /**
     * Get current customer email.
     */
    val customerEmail: String?

    /**
     * Reset the customer session.
     */
    fun resetSession()

    /**
     * Identify customer by email.
     * @return The customer if found, null otherwise.
     */
    suspend fun identifyCustomer(email: String): EcommerceCustomer?

    /**
     * Process user message and generate response.
     */
    suspend fun processMessage(
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message> = emptyList()
    ): String

    /**
     * Update the AI model used by the agent.
     */
    fun setModel(model: AIModel)
}
