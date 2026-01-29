package org.example.mykmpapp.data.email

/**
 * Cross-platform email service interface.
 * Provides email notification functionality for address updates.
 */
interface EmailService {
    /**
     * Sends address update confirmation email to customer.
     *
     * @param customerEmail Recipient email address
     * @param orderNumber Order number (e.g., "#000123")
     * @param street Street address line
     * @param city City name
     * @param postcode Postal/ZIP code
     * @return true if sent successfully, false otherwise
     */
    suspend fun sendAddressUpdateConfirmation(
        customerEmail: String,
        orderNumber: String,
        street: String,
        city: String,
        postcode: String
    ): Boolean

    /**
     * Sends return confirmation email with store return address.
     *
     * @param customerEmail Customer's email address
     * @param customerName Customer's full name
     * @param orderNumber Order number (e.g., "#000123")
     * @param returnId Return request ID
     * @param returnReason Customer's reason for return
     * @param storeName Store name
     * @param storeAddressLine1 Store street address
     * @param storeCity Store city
     * @param storeState Store state/province
     * @param storeZipCode Store ZIP/postal code
     * @param storePhoneNumber Store contact phone number
     * @return true if sent successfully, false otherwise
     */
    suspend fun sendReturnConfirmation(
        customerEmail: String,
        customerName: String,
        orderNumber: String,
        returnId: Long,
        returnReason: String,
        storeName: String,
        storeAddressLine1: String,
        storeCity: String,
        storeState: String,
        storeZipCode: String,
        storePhoneNumber: String
    ): Boolean
}

/**
 * Platform-specific email service factory.
 * Each platform provides its own implementation.
 */
expect object EmailServiceFactory {
    fun create(): EmailService
}
