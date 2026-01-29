package org.example.mykmpapp.data.repository.ecommerce

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.example.mykmpapp.data.model.ecommerce.OrderStatus
import org.example.mykmpapp.data.model.ecommerce.ProductReturn
import org.example.mykmpapp.data.model.ecommerce.ReturnStatus
import org.example.mykmpapp.data.model.ecommerce.ReturnWithOrder
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing product return requests.
 */
class ReturnRepository(private val database: ChatDatabase) {

    /**
     * Gets a return request by ID.
     */
    suspend fun getReturnById(id: Long): ProductReturn? = withContext(Dispatchers.Default) {
        database.productReturnQueries
            .selectReturnById(id)
            .executeAsOneOrNull()
            ?.toReturn()
    }

    /**
     * Gets return requests for an order.
     */
    suspend fun getReturnsByOrderId(orderId: Long): List<ProductReturn> = withContext(Dispatchers.Default) {
        database.productReturnQueries
            .selectReturnsByOrderId(orderId)
            .executeAsList()
            .map { it.toReturn() }
    }

    /**
     * Gets return requests for a customer (through their orders).
     */
    suspend fun getReturnsByCustomerId(customerId: Long): List<ProductReturn> = withContext(Dispatchers.Default) {
        database.productReturnQueries
            .selectReturnsByCustomerId(customerId)
            .executeAsList()
            .map { it.toReturn() }
    }

    /**
     * Checks if a return already exists for an order.
     */
    suspend fun returnExistsForOrder(orderId: Long): Boolean = withContext(Dispatchers.Default) {
        database.productReturnQueries
            .returnExistsForOrder(orderId)
            .executeAsOne()
    }

    /**
     * Creates a new return request.
     * Returns the created return ID, or null if creation failed.
     */
    suspend fun createReturn(
        orderId: Long,
        reason: String
    ): Long? = withContext(Dispatchers.Default) {
        val requestedAt = Clock.System.now().toEpochMilliseconds()

        database.productReturnQueries.insertReturn(
            order_id = orderId,
            reason = reason,
            status = ReturnStatus.PENDING.name,
            requested_at = requestedAt
        )

        // Get the last inserted ID
        // Note: SQLDelight doesn't have a direct way to get last insert ID,
        // so we query for the return we just created
        database.productReturnQueries
            .selectReturnsByOrderId(orderId)
            .executeAsList()
            .maxByOrNull { it.requested_at }
            ?.id
    }

    /**
     * Updates a return status.
     */
    suspend fun updateReturnStatus(id: Long, status: ReturnStatus) = withContext(Dispatchers.Default) {
        database.productReturnQueries.updateReturnStatus(
            status = status.name,
            id = id
        )
    }

    /**
     * Inserts a return with specific ID (for seeding).
     */
    suspend fun insertReturnWithId(
        id: Long,
        orderId: Long,
        reason: String,
        status: ReturnStatus,
        requestedAt: Long
    ) = withContext(Dispatchers.Default) {
        database.productReturnQueries.insertReturnWithId(
            id = id,
            order_id = orderId,
            reason = reason,
            status = status.name,
            requested_at = requestedAt
        )
    }
}

/**
 * Extension function to convert database return to domain model.
 */
private fun org.example.mykmpapp.database.ProductReturn.toReturn(): ProductReturn {
    return ProductReturn(
        id = id,
        orderId = order_id,
        reason = reason,
        status = try {
            ReturnStatus.valueOf(status)
        } catch (e: IllegalArgumentException) {
            ReturnStatus.PENDING
        },
        requestedAt = Instant.fromEpochMilliseconds(requested_at)
    )
}
