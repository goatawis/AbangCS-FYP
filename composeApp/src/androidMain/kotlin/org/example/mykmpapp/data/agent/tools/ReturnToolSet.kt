package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.example.mykmpapp.data.email.EmailService
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository
import org.example.mykmpapp.data.repository.ecommerce.ReturnRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreRepository

/**
 * Tools for managing product return requests.
 */
@LLMDescription("Tools for managing product return requests.")
class ReturnToolSet(
    private val returnRepository: ReturnRepository,
    private val orderRepository: OrderRepository,
    private val customerRepository: EcommerceCustomerRepository,
    private val storeRepository: StoreRepository,
    private val emailService: EmailService
) : ToolSet {

    @Tool
    @LLMDescription("Check if an order is eligible for return. Orders must be in DELIVERED status to be eligible.")
    suspend fun checkReturnEligibility(
        @LLMDescription("The order number to check") orderNumber: String,
        @LLMDescription("The customer's ID for verification") customerId: Long
    ): String {
        val normalizedOrderNumber = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val order = orderRepository.getOrderByNumberAndCustomerId(normalizedOrderNumber, customerId)
            ?: return "Order $normalizedOrderNumber not found or does not belong to this customer."

        val hasExistingReturn = returnRepository.returnExistsForOrder(order.id)

        return buildString {
            appendLine("Return Eligibility for ${order.orderNumber}:")
            appendLine("- Order Status: ${order.status.displayName}")
            appendLine("- Eligible for Return: ${if (order.canBeReturned) "Yes" else "No"}")
            if (hasExistingReturn) {
                appendLine("- Note: A return request already exists for this order.")
            }
            if (!order.canBeReturned) {
                appendLine("- Reason: Returns are only available for orders with DELIVERED status.")
            }
        }
    }

    @Tool
    @LLMDescription("Create a return request for a delivered order. Only works for orders in DELIVERED status. ALWAYS confirm with the customer before creating a return.")
    suspend fun createReturnRequest(
        @LLMDescription("The order number to return") orderNumber: String,
        @LLMDescription("The customer's ID for verification") customerId: Long,
        @LLMDescription("The reason for the return provided by the customer") reason: String,
        @LLMDescription("Whether the customer has explicitly confirmed they want to proceed with the return") customerConfirmed: Boolean = false
    ): String {
        if (!customerConfirmed) {
            return "CONFIRMATION_REQUIRED: Please confirm with the customer that they want to create a return request for order $orderNumber with reason: '$reason'"
        }

        val normalizedOrderNumber = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val order = orderRepository.getOrderByNumberAndCustomerId(normalizedOrderNumber, customerId)
            ?: return "Order $normalizedOrderNumber not found or does not belong to this customer."

        if (!order.canBeReturned) {
            return "Cannot create return: Order ${order.orderNumber} is not eligible for return. Current status: ${order.status.displayName}. Only DELIVERED orders can be returned."
        }

        if (returnRepository.returnExistsForOrder(order.id)) {
            return "A return request already exists for order ${order.orderNumber}. Would you like to check its status?"
        }

        val returnId = returnRepository.createReturn(order.id, reason)
        return if (returnId != null) {
            // Send confirmation email asynchronously (non-blocking)
            sendReturnConfirmationEmailAsync(order.customerId, normalizedOrderNumber, returnId, reason)

            "Return request created successfully for order ${order.orderNumber}. Return ID: $returnId. Our team will review your request and contact you within 1-2 business days."
        } else {
            "Failed to create return request. Please try again or contact support."
        }
    }

    @Tool
    @LLMDescription("Get return requests for a customer.")
    suspend fun getCustomerReturns(
        @LLMDescription("The customer's ID") customerId: Long
    ): String {
        val returns = returnRepository.getReturnsByCustomerId(customerId)
        return if (returns.isEmpty()) {
            "No return requests found for this customer."
        } else {
            buildString {
                appendLine("Return Requests:")
                returns.forEach { ret ->
                    appendLine("- Return ID: ${ret.id}")
                    appendLine("  Order ID: ${ret.orderId}")
                    appendLine("  Status: ${ret.status.displayName}")
                    appendLine("  Reason: ${ret.reason}")
                    appendLine("  Requested: ${formatDate(ret.requestedAt.toEpochMilliseconds())}")
                }
            }
        }
    }

    private fun formatDate(epochMillis: Long): String {
        val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(epochMillis)
        return instant.toString().substringBefore('T')  // Simple ISO date format (YYYY-MM-DD)
    }

    /**
     * Sends return confirmation email asynchronously.
     * Non-blocking - doesn't affect return creation flow if email fails.
     */
    private fun sendReturnConfirmationEmailAsync(
        customerId: Long,
        orderNumber: String,
        returnId: Long,
        reason: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Fetch customer details
                val customer = customerRepository.getCustomerById(customerId)
                if (customer == null) {
                    println("⚠ Cannot send return email: Customer $customerId not found")
                    return@launch
                }

                // Fetch store details (Store ID = 1 per requirements)
                val store = storeRepository.getStoreById(1)
                if (store == null) {
                    println("⚠ Cannot send return email: Store 1 not found")
                    return@launch
                }

                // Send email
                val success = emailService.sendReturnConfirmation(
                    customerEmail = customer.email,
                    customerName = customer.fullName,
                    orderNumber = orderNumber,
                    returnId = returnId,
                    returnReason = reason,
                    storeName = store.name,
                    storeAddressLine1 = store.address_line_1,
                    storeCity = store.city,
                    storeState = store.state,
                    storeZipCode = store.zip_code,
                    storePhoneNumber = store.phone_number
                )

                if (success) {
                    println("✓ Return confirmation email sent to ${customer.email}")
                } else {
                    println("⚠ Failed to send return confirmation email")
                }
            } catch (e: Exception) {
                println("⚠ Error sending return confirmation email: ${e.message}")
            }
        }
    }
}
