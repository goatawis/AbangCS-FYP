package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository

/**
 * Tools for customer account operations and verification.
 */
@LLMDescription("Tools for customer account operations and verification.")
class CustomerToolSet(
    private val customerRepository: EcommerceCustomerRepository
) : ToolSet {

    @Tool
    @LLMDescription("Verify and identify a customer by their email address. Returns customer details if found.")
    suspend fun verifyCustomerByEmail(
        @LLMDescription("The customer's email address to look up") email: String
    ): String {
        val customer = customerRepository.getCustomerByEmail(email.trim())
        return if (customer != null) {
            """
            Customer verified:
            - Name: ${customer.fullName}
            - Email: ${customer.email}
            - Phone: ${customer.phoneNumber ?: "Not provided"}
            - Customer ID: ${customer.id}
            - Account created: ${formatDate(customer.createdAt.toEpochMilliseconds())}
            """.trimIndent()
        } else {
            "No customer found with email: $email. Please verify the email address."
        }
    }

    @Tool
    @LLMDescription("Get customer information by their customer ID. Useful for retrieving details of an already identified customer.")
    suspend fun getCustomerById(
        @LLMDescription("The unique customer ID") customerId: Long
    ): String {
        val customer = customerRepository.getCustomerById(customerId)
        return if (customer != null) {
            """
            Customer Details:
            - Name: ${customer.fullName}
            - Email: ${customer.email}
            - Phone: ${customer.phoneNumber ?: "Not provided"}
            """.trimIndent()
        } else {
            "Customer with ID $customerId not found."
        }
    }

    private fun formatDate(epochMillis: Long): String {
        val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(epochMillis)
        return instant.toString().substringBefore('T')  // Simple ISO date format (YYYY-MM-DD)
    }
}
