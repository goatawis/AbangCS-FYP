package org.example.mykmpapp.data.agent

/**
 * Sealed class representing different intents that the customer service agent can handle.
 */
sealed class CustomerServiceIntent {
    /**
     * User is greeting or starting conversation.
     */
    object Greeting : CustomerServiceIntent()

    /**
     * User needs to provide their email for identification.
     */
    object NeedEmail : CustomerServiceIntent()

    /**
     * User provided an email address.
     */
    data class EmailProvided(val email: String) : CustomerServiceIntent()

    /**
     * User is asking about order status.
     */
    data class OrderStatus(val orderNumber: String?) : CustomerServiceIntent()

    /**
     * User is asking about product inventory/availability.
     */
    data class InventoryCheck(
        val productName: String,
        val color: String? = null,
        val size: String? = null
    ) : CustomerServiceIntent()

    /**
     * User wants to request a return.
     */
    data class ReturnRequest(val orderNumber: String?) : CustomerServiceIntent()

    /**
     * User wants to update their shipping address for an order.
     */
    data class AddressUpdate(val orderNumber: String?) : CustomerServiceIntent()

    /**
     * User wants to check a voucher/discount code.
     */
    data class VoucherCheck(val code: String) : CustomerServiceIntent()

    /**
     * User is asking about their orders in general (list all orders).
     */
    object ListOrders : CustomerServiceIntent()

    /**
     * General query that doesn't match specific intents.
     */
    data class GeneralQuery(val query: String) : CustomerServiceIntent()

    /**
     * User is asking about store locations or which store is nearest.
     */
    data class StoreLocation(
        val cityOrLocation: String? = null,
        val isNearestQuery: Boolean = false
    ) : CustomerServiceIntent()

    /**
     * User is asking if a product is available at a specific store.
     */
    data class ProductAtStore(
        val productName: String,
        val storeName: String? = null
    ) : CustomerServiceIntent()

    /**
     * Could not determine the intent.
     */
    object Unknown : CustomerServiceIntent()
}
