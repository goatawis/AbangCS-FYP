package org.example.mykmpapp.data.model.ecommerce

import androidx.compose.runtime.Immutable
import kotlinx.datetime.Instant

/**
 * Order status enum representing the state of an e-commerce order.
 */
enum class OrderStatus(val displayName: String) {
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

/**
 * Return status enum representing the state of a return request.
 */
enum class ReturnStatus(val displayName: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    COMPLETED("Completed")
}

/**
 * Address type enum.
 */
enum class AddressType {
    SHIPPING,
    BILLING
}

/**
 * E-commerce customer data class.
 */
@Immutable
data class EcommerceCustomer(
    val id: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String?,
    val createdAt: Instant
)

/**
 * Customer address data class.
 */
@Immutable
data class CustomerAddress(
    val id: Long,
    val customerId: Long,
    val addressLine1: String,
    val city: String,
    val zipCode: String,
    val addressType: AddressType
) {
    val formattedAddress: String
        get() = "$addressLine1, $city $zipCode"
}

/**
 * Product category data class.
 */
@Immutable
data class ProductCategory(
    val id: Long,
    val name: String,
    val slug: String
)

/**
 * Product data class.
 */
@Immutable
data class Product(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val description: String,
    val basePrice: Double,
    val rating: Double?
)

/**
 * Product variant (SKU-level) data class.
 */
@Immutable
data class ProductVariant(
    val id: Long,
    val productId: Long,
    val sku: String,
    val color: String?,
    val size: String?,
    val stockQuantity: Int
) {
    val isInStock: Boolean
        get() = stockQuantity > 0

    val stockStatus: String
        get() = when {
            stockQuantity == 0 -> "Out of stock"
            stockQuantity <= 5 -> "$stockQuantity left in stock"
            else -> "In stock"
        }
}

/**
 * Product variant with product details.
 */
@Immutable
data class ProductVariantWithDetails(
    val variant: ProductVariant,
    val productName: String,
    val basePrice: Double
) {
    val displayName: String
        get() = buildString {
            append(productName)
            variant.color?.let { append(" - $it") }
            variant.size?.let { append(" ($it)") }
        }
}

/**
 * E-commerce order data class.
 */
@Immutable
data class EcommerceOrder(
    val id: Long,
    val customerId: Long,
    val shippingAddressId: Long?,
    val orderNumber: String,
    val status: OrderStatus,
    val totalAmount: Double,
    val orderDate: Instant,
    val trackingNumber: String?
) {
    val canBeReturned: Boolean
        get() = status == OrderStatus.DELIVERED

    val canUpdateAddress: Boolean
        get() = status == OrderStatus.PROCESSING

    val statusMessage: String
        get() = when (status) {
            OrderStatus.PROCESSING -> "Your order is being processed"
            OrderStatus.SHIPPED -> "Your order has been shipped${trackingNumber?.let { " (Tracking: $it)" } ?: ""}"
            OrderStatus.DELIVERED -> "Your order has been delivered"
            OrderStatus.CANCELLED -> "This order was cancelled"
        }
}

/**
 * Order with customer information.
 */
@Immutable
data class OrderWithCustomer(
    val order: EcommerceOrder,
    val customerName: String,
    val customerEmail: String
)

/**
 * Order item (line item) data class.
 */
@Immutable
data class OrderItem(
    val id: Long,
    val orderId: Long,
    val variantId: Long,
    val quantity: Int,
    val unitPrice: Double
) {
    val totalPrice: Double
        get() = quantity * unitPrice
}

/**
 * Order item with product details.
 */
@Immutable
data class OrderItemWithDetails(
    val id: Long,
    val orderId: Long,
    val variantId: Long,
    val quantity: Int,
    val unitPrice: Double,
    val productName: String,
    val color: String?,
    val size: String?,
    val sku: String
) {
    val totalPrice: Double
        get() = quantity * unitPrice

    val displayName: String
        get() = buildString {
            append(productName)
            color?.let { append(" - $it") }
            size?.let { append(" ($it)") }
        }
}

/**
 * Product return request data class.
 */
@Immutable
data class ProductReturn(
    val id: Long,
    val orderId: Long,
    val reason: String,
    val status: ReturnStatus,
    val requestedAt: Instant
)

/**
 * Return with order information.
 */
@Immutable
data class ReturnWithOrder(
    val returnRequest: ProductReturn,
    val orderNumber: String,
    val orderStatus: OrderStatus,
    val customerId: Long
)

/**
 * Voucher/discount code data class.
 */
@Immutable
data class Voucher(
    val id: Long,
    val code: String,
    val discountPercent: Int,
    val minSpend: Double,
    val expiryDate: Instant,
    val isActive: Boolean
) {
    fun isValid(currentTime: Instant, cartTotal: Double? = null): Boolean {
        if (!isActive) return false
        if (currentTime > expiryDate) return false
        if (cartTotal != null && cartTotal < minSpend) return false
        return true
    }

    fun getValidationMessage(currentTime: Instant, cartTotal: Double? = null): String {
        return when {
            !isActive -> "This voucher code is no longer active"
            currentTime > expiryDate -> "This voucher code has expired"
            cartTotal != null && cartTotal < minSpend ->
                "Minimum spend of $${"%.2f".format(minSpend)} required to use this voucher"
            else -> "Valid! $discountPercent% discount will be applied"
        }
    }
}
