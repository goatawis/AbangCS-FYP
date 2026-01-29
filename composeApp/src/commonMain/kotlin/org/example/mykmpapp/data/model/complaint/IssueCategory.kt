package org.example.mykmpapp.data.model.complaint

/**
 * Categories for customer complaints
 */
enum class IssueCategory(val displayName: String) {
    DELIVERY("Delivery Issue"),
    PRODUCT_QUALITY("Product Quality"),
    BILLING("Billing/Payment"),
    ORDER_STATUS("Order Status"),
    REFUND("Refund Request"),
    OTHER("Other");

    companion object {
        fun fromDisplayName(name: String): IssueCategory {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: OTHER
        }
    }
}
