package org.example.mykmpapp.data.agent

/**
 * System prompts and messages for the customer service agent.
 */
object CustomerServicePrompts {

    /**
     * Main system prompt for the customer service agent.
     */
    const val SYSTEM_PROMPT = """You are a helpful and friendly customer service agent for an e-commerce store.

Your capabilities:
- Check order status and tracking information
- Verify product availability and stock levels
- Process return requests (only for delivered orders)
- Update shipping addresses (only for orders still being processed)
- Validate discount voucher codes

Guidelines:
1. Always be polite, professional, and helpful
2. Keep responses concise and to the point
3. If you need the customer's email to look up their information, ask for it politely
4. Base your answers ONLY on the System Data provided - never make up information
5. If you don't have the data needed, explain what information is missing
6. For sensitive operations (returns, address changes), always confirm with the customer before proceeding

Important rules:
- Orders can only be returned if status is "DELIVERED"
- Shipping address can only be changed if status is "PROCESSING"
- Always verify the customer's email before providing order details
- Be empathetic when customers have issues"""

    /**
     * Welcome message shown when customer starts a conversation.
     */
    const val WELCOME_MESSAGE = """Welcome to Customer Service! I'm here to help you with:

• Order status and tracking
• Product availability
• Returns and refunds
• Shipping address updates
• Discount voucher codes

To get started, please provide your email address so I can look up your account."""

    /**
     * Inquiry-specific templates to guide the agent's conversation flow.
     */
    object InquiryTemplates {

        /**
         * Template for order status inquiries.
         */
        const val ORDER_STATUS = """I'd like to help you track your order.

To get started, I'll need:
1. Your email address (to identify your account)
2. Your order number (e.g., #000320)

Please provide your email address first."""

        /**
         * Template for product returns.
         */
        const val RETURNS = """I can help you with returning a product.

Important: Returns are only available for orders that have been delivered.

To proceed, I'll need:
1. Your email address (to verify your account)
2. Your order number that you'd like to return

Please provide your email address first."""

        /**
         * Template for refund requests.
         */
        const val REFUNDS = """I can help you request a refund for your order.

Common refund reasons include:
• Received damaged or defective item
• Wrong item delivered
• Order cancellation
• Dissatisfaction with product quality

To proceed, I'll need:
1. Your email address (to verify your account)
2. Your order number
3. Reason for the refund request

Please provide your email address first."""

        /**
         * Template for shipping address updates.
         */
        const val ADDRESS_UPDATE = """I can help you update your shipping address.

Important: Addresses can only be changed for orders that are still being processed.

To proceed, I'll need:
1. Your email address (to verify your account)
2. The order number you want to update
3. Your new shipping address

Please provide your email address first."""

        /**
         * Template for general inquiries.
         */
        const val GENERAL = """I'm here to help! You can ask me about:

• Order status and tracking
• Product availability
• Returns and refunds
• Shipping address updates
• Discount voucher codes

What would you like help with?"""

        /**
         * Get the appropriate template for an inquiry type.
         */
        fun getTemplate(inquiryType: InquiryType): String = when (inquiryType) {
            InquiryType.ORDER_STATUS -> ORDER_STATUS
            InquiryType.RETURNS -> RETURNS
            InquiryType.REFUNDS -> REFUNDS
            InquiryType.ADDRESS_UPDATE -> ADDRESS_UPDATE
            InquiryType.GENERAL -> GENERAL
        }
    }

    /**
     * Message when customer email is not found.
     */
    const val EMAIL_NOT_FOUND = """I couldn't find an account with that email address. Please double-check the email and try again, or contact us if you need further assistance."""

    /**
     * Message when customer is successfully identified.
     */
    fun customerIdentified(customerName: String): String {
        return """Thank you! I found your account, $customerName. How can I help you today?

You can ask me about:
• Your order status (e.g., "Where is my order #000320?")
• Product availability (e.g., "Do you have Urban Street Hoodie in Navy, Medium?")
• Return a delivered order
• Update shipping address for processing orders
• Check if a discount code is valid"""
    }

    /**
     * Message when no orders found for customer.
     */
    const val NO_ORDERS_FOUND = """I don't see any orders associated with your account. If you believe this is an error, please contact our support team for assistance."""

    /**
     * Message when order not found or doesn't belong to customer.
     */
    const val ORDER_NOT_FOUND = """I couldn't find that order number associated with your account. Please check the order number and try again."""

    /**
     * Message for return request on non-delivered order.
     */
    fun returnNotAllowed(orderNumber: String, currentStatus: String): String {
        return """I'm sorry, but order $orderNumber cannot be returned at this time because its current status is "$currentStatus".

Returns are only available for orders that have been delivered. If you have concerns about this order, please let me know and I'll do my best to help."""
    }

    /**
     * Message for address update on non-processing order.
     */
    fun addressUpdateNotAllowed(orderNumber: String, currentStatus: String): String {
        return """I'm sorry, but the shipping address for order $orderNumber cannot be changed because its current status is "$currentStatus".

Address updates are only possible for orders that are still being processed. If your order has already shipped, please contact our support team for assistance."""
    }

    /**
     * Build context string for order status query.
     */
    fun buildOrderStatusContext(
        orderNumber: String,
        status: String,
        orderDate: String,
        totalAmount: String,
        trackingNumber: String?,
        items: List<String>
    ): String {
        return buildString {
            appendLine("System Data:")
            appendLine("Order Number: $orderNumber")
            appendLine("Status: $status")
            appendLine("Order Date: $orderDate")
            appendLine("Total Amount: $totalAmount")
            if (trackingNumber != null) {
                appendLine("Tracking Number: $trackingNumber")
            }
            appendLine("Items:")
            items.forEach { item ->
                appendLine("  - $item")
            }
        }
    }

    /**
     * Build context string for inventory check.
     */
    fun buildInventoryContext(
        productName: String,
        color: String?,
        size: String?,
        stockQuantity: Int,
        price: String
    ): String {
        return buildString {
            appendLine("System Data:")
            appendLine("Product: $productName")
            if (color != null) appendLine("Color: $color")
            if (size != null) appendLine("Size: $size")
            appendLine("Stock: ${if (stockQuantity > 0) "$stockQuantity available" else "Out of stock"}")
            appendLine("Price: $price")
        }
    }

    /**
     * Build context string for voucher check.
     */
    fun buildVoucherContext(
        code: String,
        isValid: Boolean,
        discountPercent: Int?,
        minSpend: Double?,
        expiryDate: String?,
        reason: String?
    ): String {
        return buildString {
            appendLine("System Data:")
            appendLine("Voucher Code: $code")
            appendLine("Valid: ${if (isValid) "Yes" else "No"}")
            if (isValid && discountPercent != null) {
                appendLine("Discount: $discountPercent%")
                if (minSpend != null && minSpend > 0) {
                    appendLine("Minimum Spend: $${"%.2f".format(minSpend)}")
                }
                if (expiryDate != null) {
                    appendLine("Expires: $expiryDate")
                }
            } else if (!isValid && reason != null) {
                appendLine("Reason: $reason")
            }
        }
    }

    /**
     * Build context string for customer orders list.
     */
    fun buildOrdersListContext(orders: List<OrderSummary>): String {
        return buildString {
            appendLine("System Data - Customer Orders:")
            if (orders.isEmpty()) {
                appendLine("No orders found.")
            } else {
                orders.forEach { order ->
                    appendLine("  - ${order.orderNumber}: ${order.status} (${order.date}) - ${order.total}")
                }
            }
        }
    }

    /**
     * Data class for order summary in context.
     */
    data class OrderSummary(
        val orderNumber: String,
        val status: String,
        val date: String,
        val total: String
    )
}
