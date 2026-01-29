package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository

/**
 * Tools for order lookup, status checking, and order management.
 */
@LLMDescription("Tools for order lookup, status checking, and order management.")
class OrderToolSet(
    private val orderRepository: OrderRepository
) : ToolSet {

    @Tool
    @LLMDescription("Get all orders for a customer. Use this when customer asks about their orders without specifying an order number.")
    suspend fun getCustomerOrders(
        @LLMDescription("The customer's unique ID (obtained from customer verification)") customerId: Long
    ): String {
        val orders = orderRepository.getOrdersByCustomerId(customerId)
        return if (orders.isEmpty()) {
            "No orders found for this customer."
        } else {
            buildString {
                appendLine("Customer's Orders:")
                orders.forEach { order ->
                    appendLine("- ${order.orderNumber}: ${order.status.displayName} (${formatDate(order.orderDate.toEpochMilliseconds())}) - $${String.format("%.2f", order.totalAmount)}")
                }
            }
        }
    }

    @Tool
    @LLMDescription("Get detailed information about a specific order including items, status, and tracking. ALWAYS verify the order belongs to the customer using their customerId.")
    suspend fun getOrderDetails(
        @LLMDescription("The order number (e.g., #000320)") orderNumber: String,
        @LLMDescription("The customer's ID for verification") customerId: Long
    ): String {
        val normalizedOrderNumber = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val order = orderRepository.getOrderByNumberAndCustomerId(normalizedOrderNumber, customerId)
            ?: return "Order $normalizedOrderNumber not found or does not belong to this customer."

        val items = orderRepository.getOrderItemsWithDetails(order.id)

        return buildString {
            appendLine("Order Details:")
            appendLine("- Order Number: ${order.orderNumber}")
            appendLine("- Status: ${order.status.displayName}")
            appendLine("- Order Date: ${formatDate(order.orderDate.toEpochMilliseconds())}")
            appendLine("- Total: $${String.format("%.2f", order.totalAmount)}")
            if (order.trackingNumber != null) {
                appendLine("- Tracking Number: ${order.trackingNumber}")
            }
            appendLine("- Can be returned: ${if (order.canBeReturned) "Yes" else "No"}")
            appendLine("- Can update address: ${if (order.canUpdateAddress) "Yes" else "No"}")
            appendLine("\nItems:")
            items.forEach { item ->
                appendLine("  - ${item.quantity}x ${item.displayName} @ $${String.format("%.2f", item.unitPrice)}")
            }
        }
    }

    @Tool
    @LLMDescription("Check the current status and tracking information for an order.")
    suspend fun checkOrderStatus(
        @LLMDescription("The order number to check") orderNumber: String,
        @LLMDescription("The customer's ID for verification") customerId: Long
    ): String {
        val normalizedOrderNumber = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val order = orderRepository.getOrderByNumberAndCustomerId(normalizedOrderNumber, customerId)
            ?: return "Order $normalizedOrderNumber not found or does not belong to this customer."

        return buildString {
            appendLine("Order ${order.orderNumber} Status:")
            appendLine("- Current Status: ${order.status.displayName}")
            appendLine("- Status Message: ${order.statusMessage}")
            if (order.trackingNumber != null) {
                appendLine("- Tracking Number: ${order.trackingNumber}")
            }
        }
    }

    private fun formatDate(epochMillis: Long): String {
        val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(epochMillis)
        return instant.toString().substringBefore('T')  // Simple ISO date format (YYYY-MM-DD)
    }
}
