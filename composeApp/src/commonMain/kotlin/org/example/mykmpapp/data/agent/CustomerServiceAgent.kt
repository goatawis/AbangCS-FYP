package org.example.mykmpapp.data.agent

import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.ai.AIRepository
import org.example.mykmpapp.data.model.ecommerce.EcommerceCustomer
import org.example.mykmpapp.data.model.ecommerce.EcommerceOrder
import org.example.mykmpapp.data.model.ecommerce.OrderStatus
import org.example.mykmpapp.data.model.ecommerce.ReturnStatus
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository
import org.example.mykmpapp.data.repository.ecommerce.ProductRepository
import org.example.mykmpapp.data.repository.ecommerce.VoucherRepository
import org.example.mykmpapp.data.repository.ecommerce.ReturnRepository
import org.example.mykmpapp.data.repository.ecommerce.AddressRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreInventoryRepository

/**
 * Customer service agent that handles e-commerce queries with context injection.
 */
class CustomerServiceAgent(
    private val customerRepository: EcommerceCustomerRepository,
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository,
    private val voucherRepository: VoucherRepository,
    private val returnRepository: ReturnRepository,
    private val addressRepository: AddressRepository,
    private val storeRepository: StoreRepository,
    private val storeInventoryRepository: StoreInventoryRepository,
    private val aiRepository: AIRepository
) {
    /**
     * Current identified customer (null if not yet identified).
     */
    private var currentCustomer: EcommerceCustomer? = null

    /**
     * Check if customer is identified.
     */
    val isCustomerIdentified: Boolean
        get() = currentCustomer != null

    /**
     * Get current customer name.
     */
    val customerName: String?
        get() = currentCustomer?.fullName

    /**
     * Get current customer email.
     */
    val customerEmail: String?
        get() = currentCustomer?.email

    /**
     * Reset the customer session.
     */
    fun resetSession() {
        currentCustomer = null
    }

    /**
     * Identify customer by email.
     * @return The customer if found, null otherwise.
     */
    suspend fun identifyCustomer(email: String): EcommerceCustomer? {
        val customer = customerRepository.getCustomerByEmail(email.trim())
        currentCustomer = customer
        return customer
    }

    /**
     * Detect intent from user message.
     */
    fun detectIntent(message: String): CustomerServiceIntent {
        val lowerMessage = message.lowercase().trim()

        // Check for email pattern
        val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        val emailMatch = emailRegex.find(message)
        if (emailMatch != null) {
            return CustomerServiceIntent.EmailProvided(emailMatch.value)
        }

        // Check for order number pattern (#000XXX or just 000XXX)
        val orderNumberRegex = Regex("#?(\\d{6})")
        val orderMatch = orderNumberRegex.find(message)
        val orderNumber = orderMatch?.let { "#${it.groupValues[1]}" }

        // Check for voucher code (uppercase words that look like codes)
        val voucherRegex = Regex("\\b([A-Z]{2,}\\d*|\\d*[A-Z]{2,})\\b")
        val voucherMatch = voucherRegex.find(message.uppercase())

        // Intent detection based on keywords
        return when {
            // Greeting patterns
            lowerMessage.matches(Regex("^(hi|hello|hey|good morning|good afternoon|good evening).*")) -> {
                CustomerServiceIntent.Greeting
            }

            // Order status patterns
            lowerMessage.contains("order") &&
            (lowerMessage.contains("status") || lowerMessage.contains("where") ||
             lowerMessage.contains("track") || lowerMessage.contains("check")) -> {
                CustomerServiceIntent.OrderStatus(orderNumber)
            }

            // List orders pattern
            lowerMessage.contains("my order") && !lowerMessage.contains("status") -> {
                if (orderNumber != null) {
                    CustomerServiceIntent.OrderStatus(orderNumber)
                } else {
                    CustomerServiceIntent.ListOrders
                }
            }

            // Return patterns
            lowerMessage.contains("return") || lowerMessage.contains("refund") -> {
                CustomerServiceIntent.ReturnRequest(orderNumber)
            }

            // Address update patterns
            (lowerMessage.contains("address") || lowerMessage.contains("shipping")) &&
            (lowerMessage.contains("change") || lowerMessage.contains("update") ||
             lowerMessage.contains("modify")) -> {
                CustomerServiceIntent.AddressUpdate(orderNumber)
            }

            // Store location patterns - check for nearest store queries
            (lowerMessage.contains("nearest") || lowerMessage.contains("closest") ||
             lowerMessage.contains("near me") || lowerMessage.contains("nearby")) &&
            (lowerMessage.contains("store") || lowerMessage.contains("branch") ||
             lowerMessage.contains("outlet") || lowerMessage.contains("location")) -> {
                CustomerServiceIntent.StoreLocation(isNearestQuery = true)
            }

            // Store location patterns - general store queries
            (lowerMessage.contains("store") || lowerMessage.contains("branch") ||
             lowerMessage.contains("outlet") || lowerMessage.contains("location")) &&
            (lowerMessage.contains("where") || lowerMessage.contains("find") ||
             lowerMessage.contains("list") || lowerMessage.contains("all")) -> {
                val city = extractCityFromMessage(message)
                CustomerServiceIntent.StoreLocation(cityOrLocation = city, isNearestQuery = false)
            }

            // Product at store patterns - "do you have X at Y store"
            (lowerMessage.contains("at") || lowerMessage.contains("in")) &&
            (lowerMessage.contains("store") || lowerMessage.contains("branch") ||
             lowerMessage.contains("outlet")) &&
            (lowerMessage.contains("have") || lowerMessage.contains("available") ||
             lowerMessage.contains("stock")) -> {
                val (productName, storeName) = extractProductAndStoreFromMessage(message)
                CustomerServiceIntent.ProductAtStore(productName = productName, storeName = storeName)
            }

            // Inventory/stock patterns (general - no store specified)
            lowerMessage.contains("stock") || lowerMessage.contains("available") ||
            lowerMessage.contains("have") || lowerMessage.contains("inventory") -> {
                val productInfo = extractProductInfo(message)
                CustomerServiceIntent.InventoryCheck(
                    productName = productInfo.productName,
                    color = productInfo.color,
                    size = productInfo.size
                )
            }

            // Voucher/discount patterns
            lowerMessage.contains("voucher") || lowerMessage.contains("discount") ||
            lowerMessage.contains("code") || lowerMessage.contains("coupon") ||
            lowerMessage.contains("promo") -> {
                val code = voucherMatch?.value ?: extractVoucherCode(message)
                if (code != null) {
                    CustomerServiceIntent.VoucherCheck(code)
                } else {
                    CustomerServiceIntent.GeneralQuery(message)
                }
            }

            // Explicit order number without context
            orderNumber != null -> {
                CustomerServiceIntent.OrderStatus(orderNumber)
            }

            else -> CustomerServiceIntent.GeneralQuery(message)
        }
    }

    /**
     * Process user message and generate response.
     */
    suspend fun processMessage(
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val intent = detectIntent(userMessage)

        // Handle email provided
        if (intent is CustomerServiceIntent.EmailProvided) {
            val customer = identifyCustomer(intent.email)
            return if (customer != null) {
                CustomerServicePrompts.customerIdentified(customer.fullName)
            } else {
                CustomerServicePrompts.EMAIL_NOT_FOUND
            }
        }

        // If customer not identified, ask for email first
        if (!isCustomerIdentified && intent !is CustomerServiceIntent.Greeting) {
            // Check if they're asking about stock (doesn't need authentication)
            if (intent is CustomerServiceIntent.InventoryCheck) {
                return handleInventoryCheck(intent, userMessage, conversationHistory)
            }
            // Check if they're asking about vouchers (doesn't need authentication)
            if (intent is CustomerServiceIntent.VoucherCheck) {
                return handleVoucherCheck(intent, userMessage, conversationHistory)
            }
            // Check if they're asking about stores (doesn't need authentication)
            if (intent is CustomerServiceIntent.StoreLocation) {
                return handleStoreLocation(intent, userMessage, conversationHistory)
            }
            // Check if they're asking about product at store (doesn't need authentication)
            if (intent is CustomerServiceIntent.ProductAtStore) {
                return handleProductAtStore(intent, userMessage, conversationHistory)
            }
            return "To help you with your account, I'll need your email address. Could you please provide it?"
        }

        // Process intent
        return when (intent) {
            is CustomerServiceIntent.Greeting -> {
                if (isCustomerIdentified) {
                    "Hello${customerName?.let { ", $it" } ?: ""}! How can I help you today?"
                } else {
                    CustomerServicePrompts.WELCOME_MESSAGE
                }
            }

            is CustomerServiceIntent.NeedEmail -> {
                "Please provide your email address so I can look up your account."
            }

            is CustomerServiceIntent.OrderStatus -> {
                handleOrderStatus(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.ListOrders -> {
                handleListOrders(userMessage, conversationHistory)
            }

            is CustomerServiceIntent.InventoryCheck -> {
                handleInventoryCheck(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.ReturnRequest -> {
                handleReturnRequest(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.AddressUpdate -> {
                handleAddressUpdate(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.VoucherCheck -> {
                handleVoucherCheck(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.StoreLocation -> {
                handleStoreLocation(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.ProductAtStore -> {
                handleProductAtStore(intent, userMessage, conversationHistory)
            }

            is CustomerServiceIntent.GeneralQuery -> {
                generateAIResponse(userMessage, null, conversationHistory)
            }

            else -> {
                generateAIResponse(userMessage, null, conversationHistory)
            }
        }
    }

    private suspend fun handleOrderStatus(
        intent: CustomerServiceIntent.OrderStatus,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val customerId = currentCustomer?.id ?: return CustomerServicePrompts.EMAIL_NOT_FOUND

        if (intent.orderNumber == null) {
            // No specific order, list all orders
            return handleListOrders(userMessage, conversationHistory)
        }

        // Get order with security check
        val order = orderRepository.getOrderByNumberAndCustomerId(intent.orderNumber, customerId)
            ?: return CustomerServicePrompts.ORDER_NOT_FOUND

        // Get order items
        val items = orderRepository.getOrderItemsWithDetails(order.id)
        val itemDescriptions = items.map { item ->
            "${item.quantity}x ${item.displayName} @ $${String.format("%.2f", item.unitPrice)}"
        }

        // Build context
        val context = CustomerServicePrompts.buildOrderStatusContext(
            orderNumber = order.orderNumber,
            status = order.status.displayName,
            orderDate = formatDate(order.orderDate.toEpochMilliseconds()),
            totalAmount = "$${String.format("%.2f", order.totalAmount)}",
            trackingNumber = order.trackingNumber,
            items = itemDescriptions
        )

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleListOrders(
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val customerId = currentCustomer?.id ?: return CustomerServicePrompts.EMAIL_NOT_FOUND

        val orders = orderRepository.getOrdersByCustomerId(customerId)
        if (orders.isEmpty()) {
            return CustomerServicePrompts.NO_ORDERS_FOUND
        }

        val orderSummaries = orders.map { order ->
            CustomerServicePrompts.OrderSummary(
                orderNumber = order.orderNumber,
                status = order.status.displayName,
                date = formatDate(order.orderDate.toEpochMilliseconds()),
                total = "$${String.format("%.2f", order.totalAmount)}"
            )
        }

        val context = CustomerServicePrompts.buildOrdersListContext(orderSummaries)
        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleInventoryCheck(
        intent: CustomerServiceIntent.InventoryCheck,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        // Search for products/variants
        val variants = productRepository.searchVariants(
            productName = intent.productName,
            color = intent.color,
            size = intent.size
        )

        if (variants.isEmpty()) {
            return generateAIResponse(
                userMessage,
                "System Data: No products found matching \"${intent.productName}\"${intent.color?.let { " in $it" } ?: ""}${intent.size?.let { " size $it" } ?: ""}.",
                conversationHistory
            )
        }

        // If multiple variants, list them all
        if (variants.size > 1 && intent.color == null && intent.size == null) {
            val variantList = variants.map { v ->
                "${v.productName}${v.variant.color?.let { " - $it" } ?: ""}${v.variant.size?.let { " ($it)" } ?: ""}: ${v.variant.stockStatus} - $${String.format("%.2f", v.basePrice)}"
            }
            val context = buildString {
                appendLine("System Data - Available variants:")
                variantList.forEach { appendLine("  - $it") }
            }
            return generateAIResponse(userMessage, context, conversationHistory)
        }

        // Single variant or specific request
        val variant = variants.first()
        val context = CustomerServicePrompts.buildInventoryContext(
            productName = variant.productName,
            color = variant.variant.color,
            size = variant.variant.size,
            stockQuantity = variant.variant.stockQuantity,
            price = "$${String.format("%.2f", variant.basePrice)}"
        )

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleReturnRequest(
        intent: CustomerServiceIntent.ReturnRequest,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val customerId = currentCustomer?.id ?: return CustomerServicePrompts.EMAIL_NOT_FOUND

        if (intent.orderNumber == null) {
            return "Which order would you like to return? Please provide the order number (e.g., #000320)."
        }

        val order = orderRepository.getOrderByNumberAndCustomerId(intent.orderNumber, customerId)
            ?: return CustomerServicePrompts.ORDER_NOT_FOUND

        if (!order.canBeReturned) {
            return CustomerServicePrompts.returnNotAllowed(order.orderNumber, order.status.displayName)
        }

        // Check if return already exists
        if (returnRepository.returnExistsForOrder(order.id)) {
            return "A return request already exists for order ${order.orderNumber}. Would you like me to check its status?"
        }

        // Build context for AI to handle the return flow
        val context = buildString {
            appendLine("System Data:")
            appendLine("Order ${order.orderNumber} is eligible for return.")
            appendLine("Status: ${order.status.displayName}")
            appendLine("The customer wants to initiate a return.")
            appendLine("Ask the customer for their reason for the return.")
        }

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleAddressUpdate(
        intent: CustomerServiceIntent.AddressUpdate,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val customerId = currentCustomer?.id ?: return CustomerServicePrompts.EMAIL_NOT_FOUND

        if (intent.orderNumber == null) {
            return "Which order's shipping address would you like to update? Please provide the order number."
        }

        val order = orderRepository.getOrderByNumberAndCustomerId(intent.orderNumber, customerId)
            ?: return CustomerServicePrompts.ORDER_NOT_FOUND

        if (!order.canUpdateAddress) {
            return CustomerServicePrompts.addressUpdateNotAllowed(order.orderNumber, order.status.displayName)
        }

        // Get current address
        val currentAddress = order.shippingAddressId?.let { addressRepository.getAddressById(it) }

        val context = buildString {
            appendLine("System Data:")
            appendLine("Order ${order.orderNumber} is eligible for address update.")
            appendLine("Current shipping address: ${currentAddress?.formattedAddress ?: "Not set"}")
            appendLine("Ask the customer for the new shipping address details.")
        }

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleVoucherCheck(
        intent: CustomerServiceIntent.VoucherCheck,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val voucher = voucherRepository.getVoucherByCode(intent.code)

        if (voucher == null) {
            val context = CustomerServicePrompts.buildVoucherContext(
                code = intent.code,
                isValid = false,
                discountPercent = null,
                minSpend = null,
                expiryDate = null,
                reason = "Voucher code not found"
            )
            return generateAIResponse(userMessage, context, conversationHistory)
        }

        val currentTime = Clock.System.now()
        val isValid = voucher.isValid(currentTime)
        val reason = if (!isValid) voucher.getValidationMessage(currentTime) else null

        val context = CustomerServicePrompts.buildVoucherContext(
            code = voucher.code,
            isValid = isValid,
            discountPercent = if (isValid) voucher.discountPercent else null,
            minSpend = if (isValid) voucher.minSpend else null,
            expiryDate = if (isValid) formatDate(voucher.expiryDate.toEpochMilliseconds()) else null,
            reason = reason
        )

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleStoreLocation(
        intent: CustomerServiceIntent.StoreLocation,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val stores = if (intent.cityOrLocation != null) {
            storeRepository.getStoresByCity(intent.cityOrLocation)
        } else {
            storeRepository.getAllStores()
        }

        if (stores.isEmpty()) {
            val context = if (intent.cityOrLocation != null) {
                "System Data: No stores found in ${intent.cityOrLocation}. Please ask the customer to provide their location or check stores in other cities."
            } else {
                "System Data: No store information is currently available in our system."
            }
            return generateAIResponse(userMessage, context, conversationHistory)
        }

        val storeList = stores.map { store ->
            buildString {
                appendLine("  - ${store.name}")
                appendLine("    Address: ${store.address_line_1}, ${store.city}, ${store.state} ${store.zip_code}")
                appendLine("    Phone: ${store.phone_number}")
                appendLine("    Hours: ${store.operating_hours}")
            }
        }

        val context = buildString {
            appendLine("System Data - Store Locations:")
            if (intent.isNearestQuery) {
                appendLine("Note: To find the nearest store, we need the customer's coordinates or address.")
                appendLine("Available stores:")
            }
            storeList.forEach { append(it) }
            if (intent.isNearestQuery) {
                appendLine("\nAsk the customer for their location to help find the nearest store.")
            }
        }

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun handleProductAtStore(
        intent: CustomerServiceIntent.ProductAtStore,
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        // If no store name provided, check all stores
        if (intent.storeName.isNullOrBlank()) {
            // Search for product variants first
            val variants = productRepository.searchVariants(productName = intent.productName)
            if (variants.isEmpty()) {
                val context = "System Data: No products found matching \"${intent.productName}\"."
                return generateAIResponse(userMessage, context, conversationHistory)
            }

            // Get inventory for the first matching variant across all stores
            val inventoryList = mutableListOf<String>()
            for (variant in variants.take(5)) { // Limit to first 5 variants
                val inventory = storeInventoryRepository.getInventoryWithStoreForVariant(variant.variant.id)
                if (inventory.isNotEmpty()) {
                    inventory.forEach { inv ->
                        inventoryList.add("${variant.productName} (${variant.variant.color ?: ""}${variant.variant.size?.let { " $it" } ?: ""}): ${inv.quantity} in stock at ${inv.store_name} (${inv.city})")
                    }
                }
            }

            val context = if (inventoryList.isEmpty()) {
                "System Data: Product \"${intent.productName}\" was found but is not available in any of our stores currently."
            } else {
                buildString {
                    appendLine("System Data - Product Availability:")
                    inventoryList.forEach { appendLine("  - $it") }
                }
            }
            return generateAIResponse(userMessage, context, conversationHistory)
        }

        // Check product availability at specific store
        val availability = storeInventoryRepository.checkProductAvailabilityAtStore(
            productName = intent.productName,
            storeName = intent.storeName
        )

        val context = if (availability.isEmpty()) {
            "System Data: \"${intent.productName}\" is not available at the ${intent.storeName} store, or the store/product was not found."
        } else {
            buildString {
                appendLine("System Data - Product Availability at ${intent.storeName}:")
                availability.forEach { item ->
                    appendLine("  - ${item.product_name}")
                    appendLine("    Variant: ${item.color ?: "Standard"}${item.size?.let { " - Size $it" } ?: ""}")
                    appendLine("    Price: $${String.format("%.2f", item.price)}")
                    appendLine("    In Stock: ${item.quantity} units")
                    appendLine("    Store: ${item.store_name}")
                    appendLine("    Address: ${item.address_line_1}, ${item.city}")
                    appendLine("    Phone: ${item.phone_number}")
                    appendLine("    Hours: ${item.operating_hours}")
                }
            }
        }

        return generateAIResponse(userMessage, context, conversationHistory)
    }

    private suspend fun generateAIResponse(
        userMessage: String,
        context: String?,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ): String {
        val fullPrompt = if (context != null) {
            """$context

User Query: $userMessage

Based on the System Data provided above, respond to the user's query. Be helpful and concise."""
        } else {
            userMessage
        }

        return aiRepository.generateResponse(
            conversationHistory = conversationHistory,
            userMessage = fullPrompt,
            model = AIModel.GEMMA_3,  // Fixed model as per requirements
            systemPrompt = CustomerServicePrompts.SYSTEM_PROMPT
        )
    }

    /**
     * Extract product information from message.
     */
    private fun extractProductInfo(message: String): ProductInfo {
        // Common color names
        val colors = listOf("navy", "black", "white", "blue", "red", "green", "brown", "grey", "gray")
        // Common sizes
        val sizes = listOf("xs", "s", "m", "l", "xl", "xxl", "small", "medium", "large",
            "40", "41", "42", "43", "44", "45")

        val lowerMessage = message.lowercase()

        val foundColor = colors.firstOrNull { lowerMessage.contains(it) }
        val foundSize = sizes.firstOrNull {
            lowerMessage.contains(" $it ") ||
            lowerMessage.contains(" $it,") ||
            lowerMessage.contains(" $it?") ||
            lowerMessage.endsWith(" $it")
        }

        // Extract product name by removing color and size mentions
        var productName = message
        foundColor?.let { productName = productName.replace(Regex("(?i)\\b$it\\b"), "").trim() }
        foundSize?.let { productName = productName.replace(Regex("(?i)\\b$it\\b"), "").trim() }

        // Remove common question words
        val wordsToRemove = listOf("do you have", "is there", "check", "stock", "available", "in", "size", "color")
        wordsToRemove.forEach {
            productName = productName.replace(Regex("(?i)\\b$it\\b"), "").trim()
        }

        // Clean up multiple spaces and punctuation
        productName = productName.replace(Regex("\\s+"), " ")
            .replace(Regex("[?,]"), "")
            .trim()

        return ProductInfo(
            productName = if (productName.isNotBlank()) productName else message,
            color = foundColor?.replaceFirstChar { it.uppercase() },
            size = foundSize?.uppercase()
        )
    }

    /**
     * Extract voucher code from message.
     */
    private fun extractVoucherCode(message: String): String? {
        // Look for potential voucher codes (uppercase alphanumeric, 4-15 chars)
        val codeRegex = Regex("\\b([A-Z0-9]{4,15})\\b")
        val match = codeRegex.find(message.uppercase())
        return match?.groupValues?.get(1)
    }

    /**
     * Extract city name from message for store location queries.
     */
    private fun extractCityFromMessage(message: String): String? {
        // Pattern: "in <city>", "at <city>", "near <city>"
        val patterns = listOf(
            Regex("(?i)\\b(?:in|at|near)\\s+([A-Za-z\\s]+?)(?:\\s+store|\\s+branch|\\s+outlet|[?,.]|$)"),
            Regex("(?i)stores?\\s+(?:in|at|near)\\s+([A-Za-z\\s]+?)(?:[?,.]|$)")
        )

        for (pattern in patterns) {
            val match = pattern.find(message)
            if (match != null) {
                val city = match.groupValues[1].trim()
                if (city.isNotBlank() && city.length > 2) {
                    return city
                }
            }
        }
        return null
    }

    /**
     * Extract product name and store name from message for product at store queries.
     */
    private fun extractProductAndStoreFromMessage(message: String): Pair<String, String?> {
        var productName = ""
        var storeName: String? = null

        // Pattern: "do you have <product> at <store>" or "is <product> available at <store>"
        val atStorePattern = Regex("(?i)(?:have|available|stock|get)\\s+(.+?)\\s+(?:at|in)\\s+(?:the\\s+)?(.+?)\\s*(?:store|branch|outlet)?[?,.]?$")
        val atStoreMatch = atStorePattern.find(message)

        if (atStoreMatch != null) {
            productName = atStoreMatch.groupValues[1].trim()
            storeName = atStoreMatch.groupValues[2].trim()
                .replace(Regex("(?i)\\s*store\\s*$"), "")
                .replace(Regex("(?i)\\s*branch\\s*$"), "")
                .replace(Regex("(?i)\\s*outlet\\s*$"), "")
                .trim()
        } else {
            // Just extract product name
            val productPattern = Regex("(?i)(?:have|available|stock|get)\\s+(.+?)(?:[?,.]|$)")
            val productMatch = productPattern.find(message)
            if (productMatch != null) {
                productName = productMatch.groupValues[1].trim()
            } else {
                productName = message
            }
        }

        // Clean up product name
        val wordsToRemove = listOf("do you", "is there", "any", "some", "the", "a", "an")
        wordsToRemove.forEach {
            productName = productName.replace(Regex("(?i)\\b$it\\b"), "").trim()
        }
        productName = productName.replace(Regex("\\s+"), " ").trim()

        return Pair(productName, storeName?.takeIf { it.isNotBlank() })
    }

    /**
     * Format epoch milliseconds to readable date.
     */
    private fun formatDate(epochMillis: Long): String {
        val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(epochMillis)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.year}-${localDateTime.monthNumber.toString().padStart(2, '0')}-${localDateTime.dayOfMonth.toString().padStart(2, '0')}"
    }

    /**
     * Data class for product info extraction.
     */
    private data class ProductInfo(
        val productName: String,
        val color: String?,
        val size: String?
    )
}
