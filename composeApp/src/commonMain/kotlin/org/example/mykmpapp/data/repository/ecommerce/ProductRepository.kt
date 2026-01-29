package org.example.mykmpapp.data.repository.ecommerce

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.example.mykmpapp.data.model.ecommerce.Product
import org.example.mykmpapp.data.model.ecommerce.ProductCategory
import org.example.mykmpapp.data.model.ecommerce.ProductVariant
import org.example.mykmpapp.data.model.ecommerce.ProductVariantWithDetails
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing product and inventory data.
 */
class ProductRepository(private val database: ChatDatabase) {

    /**
     * Gets a product by ID.
     */
    suspend fun getProductById(id: Long): Product? = withContext(Dispatchers.Default) {
        database.productQueries
            .selectProductById(id)
            .executeAsOneOrNull()
            ?.toProduct()
    }

    /**
     * Searches products by name.
     */
    suspend fun searchProductsByName(query: String): List<Product> = withContext(Dispatchers.Default) {
        database.productQueries
            .searchProductsByName(query)
            .executeAsList()
            .map { it.toProduct() }
    }

    /**
     * Gets all products.
     */
    suspend fun getAllProducts(): List<Product> = withContext(Dispatchers.Default) {
        database.productQueries
            .selectAllProducts()
            .executeAsList()
            .map { it.toProduct() }
    }

    /**
     * Gets a variant by product ID, color, and size.
     */
    suspend fun getVariantByProductColorSize(
        productId: Long,
        color: String,
        size: String
    ): ProductVariant? = withContext(Dispatchers.Default) {
        database.productVariantQueries
            .selectVariantByProductColorSize(productId, color, size)
            .executeAsOneOrNull()
            ?.toVariant()
    }

    /**
     * Gets variants for a product.
     */
    suspend fun getVariantsByProductId(productId: Long): List<ProductVariant> = withContext(Dispatchers.Default) {
        database.productVariantQueries
            .selectVariantsByProductId(productId)
            .executeAsList()
            .map { it.toVariant() }
    }

    /**
     * Searches variants by product name and optionally color/size.
     */
    suspend fun searchVariants(
        productName: String,
        color: String? = null,
        size: String? = null
    ): List<ProductVariantWithDetails> = withContext(Dispatchers.Default) {
        when {
            color != null && size != null -> {
                database.productVariantQueries
                    .searchVariantsByNameColorSize(productName, color, size)
                    .executeAsList()
                    .map { result ->
                        ProductVariantWithDetails(
                            variant = ProductVariant(
                                id = result.id,
                                productId = result.product_id,
                                sku = result.sku,
                                color = result.color,
                                size = result.size,
                                stockQuantity = result.stock_quantity.toInt()
                            ),
                            productName = result.product_name,
                            basePrice = result.base_price
                        )
                    }
            }
            color != null -> {
                database.productVariantQueries
                    .searchVariantsByNameAndColor(productName, color)
                    .executeAsList()
                    .map { result ->
                        ProductVariantWithDetails(
                            variant = ProductVariant(
                                id = result.id,
                                productId = result.product_id,
                                sku = result.sku,
                                color = result.color,
                                size = result.size,
                                stockQuantity = result.stock_quantity.toInt()
                            ),
                            productName = result.product_name,
                            basePrice = result.base_price
                        )
                    }
            }
            size != null -> {
                database.productVariantQueries
                    .searchVariantsByNameAndSize(productName, size)
                    .executeAsList()
                    .map { result ->
                        ProductVariantWithDetails(
                            variant = ProductVariant(
                                id = result.id,
                                productId = result.product_id,
                                sku = result.sku,
                                color = result.color,
                                size = result.size,
                                stockQuantity = result.stock_quantity.toInt()
                            ),
                            productName = result.product_name,
                            basePrice = result.base_price
                        )
                    }
            }
            else -> {
                database.productVariantQueries
                    .searchVariantsByName(productName)
                    .executeAsList()
                    .map { result ->
                        ProductVariantWithDetails(
                            variant = ProductVariant(
                                id = result.id,
                                productId = result.product_id,
                                sku = result.sku,
                                color = result.color,
                                size = result.size,
                                stockQuantity = result.stock_quantity.toInt()
                            ),
                            productName = result.product_name,
                            basePrice = result.base_price
                        )
                    }
            }
        }
    }

    /**
     * Gets variant with product details.
     */
    suspend fun getVariantWithDetails(variantId: Long): ProductVariantWithDetails? = withContext(Dispatchers.Default) {
        database.productVariantQueries
            .selectVariantWithProduct(variantId)
            .executeAsOneOrNull()
            ?.let { result ->
                ProductVariantWithDetails(
                    variant = ProductVariant(
                        id = result.id,
                        productId = result.product_id,
                        sku = result.sku,
                        color = result.color,
                        size = result.size,
                        stockQuantity = result.stock_quantity.toInt()
                    ),
                    productName = result.product_name,
                    basePrice = result.base_price
                )
            }
    }

    /**
     * Updates variant stock quantity.
     */
    suspend fun updateVariantStock(variantId: Long, quantity: Int) = withContext(Dispatchers.Default) {
        database.productVariantQueries.updateVariantStock(
            stock_quantity = quantity.toLong(),
            id = variantId
        )
    }

    // Seeding methods

    /**
     * Inserts a category with specific ID (for seeding).
     */
    suspend fun insertCategoryWithId(
        id: Long,
        name: String,
        slug: String
    ) = withContext(Dispatchers.Default) {
        database.productCategoryQueries.insertCategoryWithId(id, name, slug)
    }

    /**
     * Inserts a product with specific ID (for seeding).
     */
    suspend fun insertProductWithId(
        id: Long,
        categoryId: Long,
        name: String,
        description: String,
        basePrice: Double,
        rating: Double?
    ) = withContext(Dispatchers.Default) {
        database.productQueries.insertProductWithId(
            id = id,
            category_id = categoryId,
            name = name,
            description = description,
            base_price = basePrice,
            rating = rating
        )
    }

    /**
     * Inserts a variant with specific ID (for seeding).
     */
    suspend fun insertVariantWithId(
        id: Long,
        productId: Long,
        sku: String,
        color: String?,
        size: String?,
        stockQuantity: Int
    ) = withContext(Dispatchers.Default) {
        database.productVariantQueries.insertVariantWithId(
            id = id,
            product_id = productId,
            sku = sku,
            color = color,
            size = size,
            stock_quantity = stockQuantity.toLong()
        )
    }

    /**
     * Gets category count (to check if seeding is needed).
     */
    suspend fun getCategoryCount(): Long = withContext(Dispatchers.Default) {
        database.productCategoryQueries.countCategories().executeAsOne()
    }
}

/**
 * Extension function to convert database product to domain model.
 */
private fun org.example.mykmpapp.database.Product.toProduct(): Product {
    return Product(
        id = id,
        categoryId = category_id,
        name = name,
        description = description,
        basePrice = base_price,
        rating = rating
    )
}

/**
 * Extension function to convert database variant to domain model.
 */
private fun org.example.mykmpapp.database.ProductVariant.toVariant(): ProductVariant {
    return ProductVariant(
        id = id,
        productId = product_id,
        sku = sku,
        color = color,
        size = size,
        stockQuantity = stock_quantity.toInt()
    )
}
