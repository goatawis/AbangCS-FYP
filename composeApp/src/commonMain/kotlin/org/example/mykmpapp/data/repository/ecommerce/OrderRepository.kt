package org.example.mykmpapp.data.repository.ecommerce

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import org.example.mykmpapp.data.model.ecommerce.EcommerceOrder
import org.example.mykmpapp.data.model.ecommerce.OrderItem
import org.example.mykmpapp.data.model.ecommerce.OrderItemWithDetails
import org.example.mykmpapp.data.model.ecommerce.OrderStatus
import org.example.mykmpapp.data.model.ecommerce.OrderWithCustomer
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing e-commerce order data.
 */
class OrderRepository(private val database: ChatDatabase) {

    /**
     * Gets an order by order number.
     */
    suspend fun getOrderByOrderNumber(orderNumber: String): EcommerceOrder? = withContext(Dispatchers.Default) {
        database.ecommerceOrderQueries
            .selectOrderByOrderNumber(orderNumber)
            .executeAsOneOrNull()
            ?.toOrder()
    }

    /**
     * Gets an order by order number, verifying it belongs to the specified customer.
     * This is important for security - customers should only access their own orders.
     */
    suspend fun getOrderByNumberAndCustomerId(
        orderNumber: String,
        customerId: Long
    ): EcommerceOrder? = withContext(Dispatchers.Default) {
        database.ecommerceOrderQueries
            .selectOrderByNumberAndCustomerId(orderNumber, customerId)
            .executeAsOneOrNull()
            ?.toOrder()
    }

    /**
     * Gets all orders for a customer.
     */
    suspend fun getOrdersByCustomerId(customerId: Long): List<EcommerceOrder> = withContext(Dispatchers.Default) {
        database.ecommerceOrderQueries
            .selectOrdersByCustomerId(customerId)
            .executeAsList()
            .map { it.toOrder() }
    }

    /**
     * Gets an order by ID.
     */
    suspend fun getOrderById(id: Long): EcommerceOrder? = withContext(Dispatchers.Default) {
        database.ecommerceOrderQueries
            .selectOrderById(id)
            .executeAsOneOrNull()
            ?.toOrder()
    }

    /**
     * Gets order items with product details for an order.
     */
    suspend fun getOrderItemsWithDetails(orderId: Long): List<OrderItemWithDetails> = withContext(Dispatchers.Default) {
        database.orderItemQueries
            .selectOrderItemsWithDetails(orderId)
            .executeAsList()
            .map { item ->
                OrderItemWithDetails(
                    id = item.id,
                    orderId = item.order_id,
                    variantId = item.variant_id,
                    quantity = item.quantity.toInt(),
                    unitPrice = item.unit_price,
                    productName = item.product_name,
                    color = item.color,
                    size = item.size,
                    sku = item.sku
                )
            }
    }

    /**
     * Updates the shipping address for an order.
     * Only allowed if order status is PROCESSING.
     */
    suspend fun updateOrderShippingAddress(orderId: Long, addressId: Long): Boolean = withContext(Dispatchers.Default) {
        val order = getOrderById(orderId) ?: return@withContext false
        if (!order.canUpdateAddress) return@withContext false

        database.ecommerceOrderQueries.updateOrderShippingAddress(
            shipping_address_id = addressId,
            id = orderId
        )
        true
    }

    /**
     * Updates order status.
     */
    suspend fun updateOrderStatus(orderId: Long, status: OrderStatus) = withContext(Dispatchers.Default) {
        database.ecommerceOrderQueries.updateOrderStatus(
            status = status.name,
            id = orderId
        )
    }

    /**
     * Inserts an order with specific ID (for seeding).
     */
    suspend fun insertOrderWithId(
        id: Long,
        customerId: Long,
        shippingAddressId: Long?,
        orderNumber: String,
        status: OrderStatus,
        totalAmount: Double,
        orderDate: Long,
        trackingNumber: String?
    ) = withContext(Dispatchers.Default) {
        database.ecommerceOrderQueries.insertOrderWithId(
            id = id,
            customer_id = customerId,
            shipping_address_id = shippingAddressId,
            order_number = orderNumber,
            status = status.name,
            total_amount = totalAmount,
            order_date = orderDate,
            tracking_number = trackingNumber
        )
    }

    /**
     * Inserts an order item with specific ID (for seeding).
     */
    suspend fun insertOrderItemWithId(
        id: Long,
        orderId: Long,
        variantId: Long,
        quantity: Int,
        unitPrice: Double
    ) = withContext(Dispatchers.Default) {
        database.orderItemQueries.insertOrderItemWithId(
            id = id,
            order_id = orderId,
            variant_id = variantId,
            quantity = quantity.toLong(),
            unit_price = unitPrice
        )
    }
}

/**
 * Extension function to convert database order to domain model.
 */
private fun org.example.mykmpapp.database.EcommerceOrder.toOrder(): EcommerceOrder {
    return EcommerceOrder(
        id = id,
        customerId = customer_id,
        shippingAddressId = shipping_address_id,
        orderNumber = order_number,
        status = try {
            OrderStatus.valueOf(status)
        } catch (e: IllegalArgumentException) {
            OrderStatus.PROCESSING
        },
        totalAmount = total_amount,
        orderDate = Instant.fromEpochMilliseconds(order_date),
        trackingNumber = tracking_number
    )
}
