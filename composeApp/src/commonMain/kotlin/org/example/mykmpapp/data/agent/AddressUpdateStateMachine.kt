package org.example.mykmpapp.data.agent

import org.example.mykmpapp.data.model.ecommerce.AddressType
import org.example.mykmpapp.data.repository.ecommerce.AddressRepository
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository

/**
 * Strict state machine for guided shipping address updates.
 * No LLM processing - deterministic flow with exact prompts.
 */
sealed class AddressUpdateState {
    object Idle : AddressUpdateState()
    object AwaitingEmail : AddressUpdateState()
    data class AwaitingOrderNumber(val email: String, val customerId: Long) : AddressUpdateState()
    data class AwaitingAddress(
        val email: String,
        val customerId: Long,
        val orderNumber: String,
        val orderId: Long
    ) : AddressUpdateState()
    data class Completed(val success: Boolean, val message: String) : AddressUpdateState()
}

data class AddressUpdateSession(
    val currentState: AddressUpdateState = AddressUpdateState.Idle,
    val conversationId: String? = null
)

class AddressUpdateStateMachine(
    private val customerRepository: EcommerceCustomerRepository,
    private val orderRepository: OrderRepository,
    private val addressRepository: AddressRepository
) {
    /**
     * Process user input based on current state.
     * Returns system response message.
     */
    suspend fun processInput(
        input: String,
        currentState: AddressUpdateState
    ): Pair<AddressUpdateState, String> {
        return when (currentState) {
            is AddressUpdateState.Idle -> {
                // Initial state - start the flow
                handleInitialState()
            }
            is AddressUpdateState.AwaitingEmail -> {
                handleEmailInput(input)
            }
            is AddressUpdateState.AwaitingOrderNumber -> {
                handleOrderNumberInput(input, currentState.email, currentState.customerId)
            }
            is AddressUpdateState.AwaitingAddress -> {
                handleAddressInput(input, currentState)
            }
            is AddressUpdateState.Completed -> {
                // Flow complete - reset or exit
                AddressUpdateState.Idle to "Address update flow has been completed."
            }
        }
    }

    private fun handleInitialState(): Pair<AddressUpdateState, String> {
        val nextState = AddressUpdateState.AwaitingEmail
        val message = "I can certainly help you update your shipping address. To get started, please enter the **email address** associated with your account."
        return nextState to message
    }

    private suspend fun handleEmailInput(input: String): Pair<AddressUpdateState, String> {
        // Validate email format
        val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        if (!emailRegex.matches(input.trim())) {
            return AddressUpdateState.AwaitingEmail to "Please enter a valid email address format (e.g., john@example.com)."
        }

        // Check if customer exists
        val customer = customerRepository.getCustomerByEmail(input.trim())
        if (customer == null) {
            return AddressUpdateState.AwaitingEmail to "I couldn't find an account with that email address. Please check for typos and try again, or enter a different email address."
        }

        // Success - move to next state
        val nextState = AddressUpdateState.AwaitingOrderNumber(input.trim(), customer.id)
        val message = "Thanks, I've located your account. Which **Order Number** would you like to update? (e.g., #000123)"
        return nextState to message
    }

    private suspend fun handleOrderNumberInput(
        input: String,
        email: String,
        customerId: Long
    ): Pair<AddressUpdateState, String> {
        // Normalize order number (add # if missing)
        val orderNumber = if (input.trim().startsWith("#")) input.trim() else "#${input.trim()}"

        // Validate order number format (#XXXXXX)
        val orderRegex = Regex("#\\d{6}")
        if (!orderRegex.matches(orderNumber)) {
            return AddressUpdateState.AwaitingOrderNumber(email, customerId) to
                "Please enter a valid order number format (e.g., #000123 or 000123)."
        }

        // Check if order exists for this customer
        val order = orderRepository.getOrderByNumberAndCustomerId(orderNumber, customerId)
        if (order == null) {
            return AddressUpdateState.AwaitingOrderNumber(email, customerId) to
                "I can't seem to find that order number under this account. Please check the number and try again."
        }

        // Check if order status allows address update (must be PROCESSING)
        if (order.status.name != "PROCESSING") {
            val errorMessage = when (order.status.name) {
                "SHIPPED", "DELIVERED" -> "I'm sorry, but Order **$orderNumber** has already been shipped, so I cannot update the address automatically. Please contact our support agent immediately for assistance."
                "CANCELED" -> "I'm sorry, but Order **$orderNumber** has been canceled. Address updates are not available for canceled orders."
                else -> "I'm sorry, but Order **$orderNumber** cannot have its address updated at this time (Status: ${order.status.displayName})."
            }
            return AddressUpdateState.Completed(false, errorMessage) to errorMessage
        }

        // Success - move to address input
        val nextState = AddressUpdateState.AwaitingAddress(email, customerId, orderNumber, order.id)
        val message = "Great, that order is still processing, so we can make changes. Please enter your **New Street Address, City, and Postcode** below following the stated format."
        return nextState to message
    }

    private suspend fun handleAddressInput(
        input: String,
        currentState: AddressUpdateState.AwaitingAddress
    ): Pair<AddressUpdateState, String> {
        // Parse address format: "Street, City, Postcode"
        val parts = input.split(",").map { it.trim() }
        if (parts.size != 3 || parts.any { it.isEmpty() }) {
            return currentState to "Please enter the address in the correct format: Street Address, City, Postcode (e.g., 123 Main St, New York, 10001)"
        }

        val (street, city, postcode) = parts

        // Create new address in database
        val newAddressId = addressRepository.createAddress(
            customerId = currentState.customerId,
            addressLine1 = street,
            city = city,
            zipCode = postcode,
            addressType = AddressType.SHIPPING
        )

        // Update order's shipping address
        val success = orderRepository.updateOrderShippingAddress(currentState.orderId, newAddressId)

        if (success) {
            println("✓ Address update successful in database")

            val successMessage = "All done! I have updated the shipping address for Order **${currentState.orderNumber}** to **$street, $city $postcode**. Your order will be shipped to the new address. Is there anything else I can help you with?"
            return AddressUpdateState.Completed(true, successMessage) to successMessage
        } else {
            println("❌ Failed to update address in database")
            val errorMessage = "I'm sorry, but I encountered an error while updating your address. Please try again or contact support for assistance."
            return AddressUpdateState.Completed(false, errorMessage) to errorMessage
        }
    }
}
