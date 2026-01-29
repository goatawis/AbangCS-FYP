package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import org.example.mykmpapp.data.repository.ecommerce.ProductRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreInventoryRepository

/**
 * Tools for product search, inventory checking, and availability queries.
 */
@LLMDescription("Tools for product search, inventory checking, and availability queries.")
class ProductToolSet(
    private val productRepository: ProductRepository,
    private val storeInventoryRepository: StoreInventoryRepository
) : ToolSet {

    @Tool
    @LLMDescription("Search for products by name and optionally filter by color and size. Returns available variants with stock information.")
    suspend fun searchProducts(
        @LLMDescription("The product name to search for (partial match supported)") productName: String,
        @LLMDescription("Optional: specific color to filter by") color: String? = null,
        @LLMDescription("Optional: specific size to filter by (e.g., S, M, L, XL or numeric sizes)") size: String? = null
    ): String {
        val variants = productRepository.searchVariants(
            productName = productName,
            color = color,
            size = size
        )

        return if (variants.isEmpty()) {
            "No products found matching '$productName'${color?.let { " in $it" } ?: ""}${size?.let { " size $it" } ?: ""}."
        } else {
            buildString {
                appendLine("Found ${variants.size} product variant(s):")
                variants.forEach { v ->
                    appendLine("- ${v.productName}${v.variant.color?.let { " - $it" } ?: ""}${v.variant.size?.let { " ($it)" } ?: ""}")
                    appendLine("  Price: $${String.format("%.2f", v.basePrice)}")
                    appendLine("  Stock: ${v.variant.stockStatus}")
                    appendLine("  SKU: ${v.variant.sku}")
                }
            }
        }
    }

    @Tool
    @LLMDescription("Check if a specific product is available at a particular store.")
    suspend fun checkProductAtStore(
        @LLMDescription("The product name to check") productName: String,
        @LLMDescription("The store name to check availability at") storeName: String
    ): String {
        val availability = storeInventoryRepository.checkProductAvailabilityAtStore(
            productName = productName,
            storeName = storeName
        )

        return if (availability.isEmpty()) {
            "'$productName' is not available at '$storeName' store, or the store/product was not found."
        } else {
            buildString {
                appendLine("Product availability at $storeName:")
                availability.forEach { item ->
                    appendLine("- ${item.product_name}")
                    appendLine("  Variant: ${item.color ?: "Standard"}${item.size?.let { " - Size $it" } ?: ""}")
                    appendLine("  Price: $${String.format("%.2f", item.price)}")
                    appendLine("  In Stock: ${item.quantity} units")
                    appendLine("  Store Address: ${item.address_line_1}, ${item.city}")
                    appendLine("  Phone: ${item.phone_number}")
                    appendLine("  Hours: ${item.operating_hours}")
                }
            }
        }
    }

    @Tool
    @LLMDescription("Find which stores have a specific product in stock.")
    suspend fun findProductInStores(
        @LLMDescription("The product name to search for") productName: String
    ): String {
        val variants = productRepository.searchVariants(productName = productName)
        if (variants.isEmpty()) {
            return "No products found matching '$productName'."
        }

        val inventoryList = mutableListOf<String>()
        for (variant in variants.take(5)) {
            val inventory = storeInventoryRepository.getInventoryWithStoreForVariant(variant.variant.id)
            inventory.forEach { inv ->
                inventoryList.add("${variant.productName} (${variant.variant.color ?: ""}${variant.variant.size?.let { " $it" } ?: ""}): ${inv.quantity} in stock at ${inv.store_name} (${inv.city})")
            }
        }

        return if (inventoryList.isEmpty()) {
            "Product '$productName' was found but is not available in any stores currently."
        } else {
            buildString {
                appendLine("Store availability for '$productName':")
                inventoryList.forEach { appendLine("- $it") }
            }
        }
    }
}
