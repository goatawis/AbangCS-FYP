package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import org.example.mykmpapp.data.repository.ecommerce.AddressRepository
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository

/**
 * Tools for managing customer shipping and billing addresses.
 */
@LLMDescription("Tools for managing customer shipping and billing addresses.")
class AddressToolSet(
    private val addressRepository: AddressRepository,
    private val orderRepository: OrderRepository,
    private val customerRepository: EcommerceCustomerRepository
) : ToolSet {

    @Tool
    @LLMDescription("Get all addresses for a customer including shipping and billing addresses.")
    suspend fun getCustomerAddresses(
        @LLMDescription("The customer's unique ID") customerId: Long
    ): String {
        val addresses = addressRepository.getAddressesByCustomerId(customerId)
        return if (addresses.isEmpty()) {
            "No addresses found for this customer."
        } else {
            buildString {
                appendLine("Customer Addresses:")
                addresses.forEach { addr ->
                    appendLine("- ${addr.addressType.name} Address (ID: ${addr.id}):")
                    appendLine("  ${addr.formattedAddress}")
                }
            }
        }
    }

    @Tool
    @LLMDescription("Create a new shipping address for a customer. Returns the new address ID which can then be used to update an order.")
    suspend fun createNewShippingAddress(
        @LLMDescription("The customer's unique ID") customerId: Long,
        @LLMDescription("The street address (e.g., '123 Main St')") addressLine1: String,
        @LLMDescription("The city name") city: String,
        @LLMDescription("The ZIP or postal code") zipCode: String
    ): String {
        val newAddressId = addressRepository.createAddress(
            customerId = customerId,
            addressLine1 = addressLine1,
            city = city,
            zipCode = zipCode,
            addressType = org.example.mykmpapp.data.model.ecommerce.AddressType.SHIPPING
        )

        return "New shipping address created successfully with ID: $newAddressId. Address: $addressLine1, $city $zipCode"
    }

    @Tool
    @LLMDescription("Check if an order's shipping address can be updated. Only orders in PROCESSING status can have their address changed.")
    suspend fun checkAddressUpdateEligibility(
        @LLMDescription("The order number") orderNumber: String,
        @LLMDescription("The customer's ID for verification") customerId: Long
    ): String {
        val normalizedOrderNumber = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val order = orderRepository.getOrderByNumberAndCustomerId(normalizedOrderNumber, customerId)
            ?: return "Order $normalizedOrderNumber not found or does not belong to this customer."

        val currentAddress = order.shippingAddressId?.let { addressRepository.getAddressById(it) }

        return buildString {
            appendLine("Address Update Eligibility for ${order.orderNumber}:")
            appendLine("- Order Status: ${order.status.displayName}")
            appendLine("- Can Update Address: ${if (order.canUpdateAddress) "Yes" else "No"}")
            if (currentAddress != null) {
                appendLine("- Current Shipping Address: ${currentAddress.formattedAddress}")
            }
            if (!order.canUpdateAddress) {
                appendLine("- Reason: Address can only be changed for orders in PROCESSING status.")
            }
        }
    }

    @Tool
    @LLMDescription("Update the shipping address for an order. Only works for orders in PROCESSING status. ALWAYS confirm with the customer before updating.")
    suspend fun updateOrderShippingAddress(
        @LLMDescription("The order number") orderNumber: String,
        @LLMDescription("The customer's ID for verification") customerId: Long,
        @LLMDescription("The address ID to set as the new shipping address") newAddressId: Long,
        @LLMDescription("Whether the customer has confirmed the address change") customerConfirmed: Boolean = false
    ): String {
        if (!customerConfirmed) {
            return "CONFIRMATION_REQUIRED: Please confirm with the customer that they want to update the shipping address for order $orderNumber to address ID: $newAddressId"
        }

        val normalizedOrderNumber = if (orderNumber.startsWith("#")) orderNumber else "#$orderNumber"
        val order = orderRepository.getOrderByNumberAndCustomerId(normalizedOrderNumber, customerId)
            ?: return "Order $normalizedOrderNumber not found or does not belong to this customer."

        if (!order.canUpdateAddress) {
            return "Cannot update address: Order ${order.orderNumber} status is ${order.status.displayName}. Only PROCESSING orders can have their address changed."
        }

        val newAddress = addressRepository.getAddressById(newAddressId)
            ?: return "Address with ID $newAddressId not found."

        val success = orderRepository.updateOrderShippingAddress(order.id, newAddressId)
        return if (success) {
            "Shipping address updated successfully for order ${order.orderNumber}. New address: ${newAddress.formattedAddress}."
        } else {
            "Failed to update shipping address. Please try again or contact support."
        }
    }
}
