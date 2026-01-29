package org.example.mykmpapp.data.repository.ecommerce

import org.example.mykmpapp.database.ChatDatabase
import org.example.mykmpapp.database.StoreInventory
import org.example.mykmpapp.database.SelectInventoryWithStoreForVariant
import org.example.mykmpapp.database.SelectInventoryWithProductForStore
import org.example.mykmpapp.database.CheckProductAvailabilityAtStore
import kotlinx.datetime.Clock

/**
 * Repository for managing store inventory data
 */
class StoreInventoryRepository(private val database: ChatDatabase) {

    private val queries = database.storeInventoryQueries

    fun getAllInventory(): List<StoreInventory> {
        return queries.selectAll().executeAsList()
    }

    fun getInventoryById(id: Long): StoreInventory? {
        return queries.selectById(id).executeAsOneOrNull()
    }

    fun getInventoryByStoreId(storeId: Long): List<StoreInventory> {
        return queries.selectByStoreId(storeId).executeAsList()
    }

    fun getInventoryByVariantId(variantId: Long): List<StoreInventory> {
        return queries.selectByVariantId(variantId).executeAsList()
    }

    fun getInventoryByStoreAndVariant(storeId: Long, variantId: Long): StoreInventory? {
        return queries.selectByStoreAndVariant(storeId, variantId).executeAsOneOrNull()
    }

    /**
     * Get inventory with store details for a specific product variant
     * Useful for answering "where can I find this product?"
     */
    fun getInventoryWithStoreForVariant(variantId: Long): List<SelectInventoryWithStoreForVariant> {
        return queries.selectInventoryWithStoreForVariant(variantId).executeAsList()
    }

    /**
     * Get inventory with product details for a specific store
     * Useful for answering "what products are available at this store?"
     */
    fun getInventoryWithProductForStore(storeId: Long): List<SelectInventoryWithProductForStore> {
        return queries.selectInventoryWithProductForStore(storeId).executeAsList()
    }

    /**
     * Check if a product is available at a specific store
     * Supports partial matching for both product name and store name
     */
    fun checkProductAvailabilityAtStore(
        productName: String,
        storeName: String
    ): List<CheckProductAvailabilityAtStore> {
        return queries.checkProductAvailabilityAtStore(productName, storeName).executeAsList()
    }

    fun insertInventory(
        storeId: Long,
        variantId: Long,
        quantity: Int
    ) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.insert(
            store_id = storeId,
            variant_id = variantId,
            quantity = quantity.toLong(),
            updated_at = now
        )
    }

    fun insertInventoryWithId(
        id: Long,
        storeId: Long,
        variantId: Long,
        quantity: Int
    ) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.insertWithId(
            id = id,
            store_id = storeId,
            variant_id = variantId,
            quantity = quantity.toLong(),
            updated_at = now
        )
    }

    fun updateInventoryQuantity(id: Long, quantity: Int) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.updateQuantity(
            id = id,
            quantity = quantity.toLong(),
            updated_at = now
        )
    }

    /**
     * Update or insert inventory record
     */
    fun upsertInventory(storeId: Long, variantId: Long, quantity: Int) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.upsert(
            store_id = storeId,
            variant_id = variantId,
            quantity = quantity.toLong(),
            updated_at = now
        )
    }

    fun deleteInventory(id: Long) {
        queries.delete(id)
    }

    fun deleteInventoryByStoreId(storeId: Long) {
        queries.deleteByStoreId(storeId)
    }

    fun deleteInventoryByVariantId(variantId: Long) {
        queries.deleteByVariantId(variantId)
    }

    fun getInventoryCount(): Long {
        return queries.countAll().executeAsOne()
    }

    fun getInventoryCountByStore(storeId: Long): Long {
        return queries.countByStoreId(storeId).executeAsOne()
    }
}
