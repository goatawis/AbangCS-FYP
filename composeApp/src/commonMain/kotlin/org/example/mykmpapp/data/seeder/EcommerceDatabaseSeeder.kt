package org.example.mykmpapp.data.seeder

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import org.example.mykmpapp.data.model.ecommerce.AddressType
import org.example.mykmpapp.data.model.ecommerce.OrderStatus
import org.example.mykmpapp.data.repository.ecommerce.AddressRepository
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository
import org.example.mykmpapp.data.repository.ecommerce.ProductRepository
import org.example.mykmpapp.data.repository.ecommerce.VoucherRepository
import kotlin.time.Duration.Companion.days

/**
 * Database seeder for e-commerce test data.
 * Populates the database with sample data for testing the customer service chatbot.
 */
class EcommerceDatabaseSeeder(
    private val customerRepository: EcommerceCustomerRepository,
    private val addressRepository: AddressRepository,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val voucherRepository: VoucherRepository
) {
    /**
     * Seeds the database with test data if not already seeded.
     * Call this on app startup.
     */
    suspend fun seedIfNeeded() = withContext(Dispatchers.Default) {
        // Check if already seeded by looking for categories
        if (productRepository.getCategoryCount() > 0) {
            return@withContext
        }

        seedCategories()
        seedProducts()
        seedVariants()
        seedCustomers()
        seedAddresses()
        seedOrders()
        seedOrderItems()
        seedVouchers()
    }

    /**
     * Force re-seed the database (useful for testing).
     * WARNING: This doesn't clear existing data, so may cause conflicts.
     */
    suspend fun forceSeed() = withContext(Dispatchers.Default) {
        seedCategories()
        seedProducts()
        seedVariants()
        seedCustomers()
        seedAddresses()
        seedOrders()
        seedOrderItems()
        seedVouchers()
    }

    private suspend fun seedCategories() {
        // Category 1: Clothing
        productRepository.insertCategoryWithId(
            id = 1,
            name = "Clothing",
            slug = "clothing"
        )
        // Category 2: Accessories
        productRepository.insertCategoryWithId(
            id = 2,
            name = "Accessories",
            slug = "accessories"
        )
        // Category 3: Footwear
        productRepository.insertCategoryWithId(
            id = 3,
            name = "Footwear",
            slug = "footwear"
        )
    }

    private suspend fun seedProducts() {
        // Product 1: Urban Street Hoodie (main test product)
        productRepository.insertProductWithId(
            id = 1,
            categoryId = 1,
            name = "Urban Street Hoodie",
            description = "Premium cotton blend hoodie with modern street style design. Features kangaroo pocket and adjustable drawstring hood.",
            basePrice = 79.99,
            rating = 4.5
        )

        // Product 2: Classic Denim Jacket
        productRepository.insertProductWithId(
            id = 2,
            categoryId = 1,
            name = "Classic Denim Jacket",
            description = "Timeless denim jacket with vintage wash. Perfect for layering.",
            basePrice = 129.99,
            rating = 4.8
        )

        // Product 3: Sports Running Shoes
        productRepository.insertProductWithId(
            id = 3,
            categoryId = 3,
            name = "Sports Running Shoes",
            description = "Lightweight running shoes with responsive cushioning and breathable mesh upper.",
            basePrice = 149.99,
            rating = 4.6
        )

        // Product 4: Leather Wallet
        productRepository.insertProductWithId(
            id = 4,
            categoryId = 2,
            name = "Leather Wallet",
            description = "Genuine leather bifold wallet with RFID protection. Multiple card slots.",
            basePrice = 49.99,
            rating = 4.3
        )
    }

    private suspend fun seedVariants() {
        // Urban Street Hoodie variants (Product 1)
        // Navy/M - Stock 5 (test: in stock)
        productRepository.insertVariantWithId(
            id = 1,
            productId = 1,
            sku = "USH-NAVY-M",
            color = "Navy",
            size = "M",
            stockQuantity = 5
        )
        // Navy/S - Stock 0 (test: out of stock)
        productRepository.insertVariantWithId(
            id = 2,
            productId = 1,
            sku = "USH-NAVY-S",
            color = "Navy",
            size = "S",
            stockQuantity = 0
        )
        // Navy/L - Stock 3
        productRepository.insertVariantWithId(
            id = 3,
            productId = 1,
            sku = "USH-NAVY-L",
            color = "Navy",
            size = "L",
            stockQuantity = 3
        )
        // Black/M - Stock 8
        productRepository.insertVariantWithId(
            id = 4,
            productId = 1,
            sku = "USH-BLK-M",
            color = "Black",
            size = "M",
            stockQuantity = 8
        )

        // Classic Denim Jacket variants (Product 2)
        productRepository.insertVariantWithId(
            id = 5,
            productId = 2,
            sku = "CDJ-BLUE-M",
            color = "Blue",
            size = "M",
            stockQuantity = 4
        )
        productRepository.insertVariantWithId(
            id = 6,
            productId = 2,
            sku = "CDJ-BLUE-L",
            color = "Blue",
            size = "L",
            stockQuantity = 2
        )

        // Sports Running Shoes variants (Product 3)
        productRepository.insertVariantWithId(
            id = 7,
            productId = 3,
            sku = "SRS-WHT-42",
            color = "White",
            size = "42",
            stockQuantity = 6
        )
        productRepository.insertVariantWithId(
            id = 8,
            productId = 3,
            sku = "SRS-BLK-42",
            color = "Black",
            size = "42",
            stockQuantity = 0
        )

        // Leather Wallet variant (Product 4 - no size)
        productRepository.insertVariantWithId(
            id = 9,
            productId = 4,
            sku = "LW-BRN",
            color = "Brown",
            size = null,
            stockQuantity = 15
        )
    }

    private suspend fun seedCustomers() {
        val now = Clock.System.now().toEpochMilliseconds()

        // Customer 1: John Doe (main test user)
        customerRepository.insertCustomerWithId(
            id = 1,
            fullName = "John Doe",
            email = "4wis2503@gmail.com",
            phoneNumber = "+1-555-0101",
            createdAt = now - (30L * 24 * 60 * 60 * 1000) // 30 days ago
        )

        // Customer 2: Jane Smith
        customerRepository.insertCustomerWithId(
            id = 2,
            fullName = "Jane Smith",
            email = "jane.smith@example.com",
            phoneNumber = "+1-555-0102",
            createdAt = now - (60L * 24 * 60 * 60 * 1000) // 60 days ago
        )

        // Customer 3: Bob Johnson
        customerRepository.insertCustomerWithId(
            id = 3,
            fullName = "Bob Johnson",
            email = "bob.johnson@example.com",
            phoneNumber = null,
            createdAt = now - (15L * 24 * 60 * 60 * 1000) // 15 days ago
        )
    }

    private suspend fun seedAddresses() {
        // John Doe's addresses
        addressRepository.insertAddressWithId(
            id = 1,
            customerId = 1,
            addressLine1 = "123 Main Street, Apt 4B",
            city = "New York",
            zipCode = "10001",
            addressType = AddressType.SHIPPING
        )
        addressRepository.insertAddressWithId(
            id = 2,
            customerId = 1,
            addressLine1 = "123 Main Street, Apt 4B",
            city = "New York",
            zipCode = "10001",
            addressType = AddressType.BILLING
        )

        // Jane Smith's address
        addressRepository.insertAddressWithId(
            id = 3,
            customerId = 2,
            addressLine1 = "456 Oak Avenue",
            city = "Los Angeles",
            zipCode = "90001",
            addressType = AddressType.SHIPPING
        )

        // Bob Johnson's address
        addressRepository.insertAddressWithId(
            id = 4,
            customerId = 3,
            addressLine1 = "789 Pine Road",
            city = "Chicago",
            zipCode = "60601",
            addressType = AddressType.SHIPPING
        )
    }

    private suspend fun seedOrders() {
        val now = Clock.System.now()

        // Order #000320 - DELIVERED (Test: Return Flow)
        // Belongs to John Doe (Customer 1)
        orderRepository.insertOrderWithId(
            id = 1,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000320",
            status = OrderStatus.DELIVERED,
            totalAmount = 159.98,
            orderDate = (now - 10.days).toEpochMilliseconds(),
            trackingNumber = "TRK123456789"
        )

        // Order #000325 - PROCESSING (Test: Address Change Flow)
        // Belongs to John Doe (Customer 1)
        orderRepository.insertOrderWithId(
            id = 2,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000325",
            status = OrderStatus.PROCESSING,
            totalAmount = 129.99,
            orderDate = (now - 1.days).toEpochMilliseconds(),
            trackingNumber = null
        )

        orderRepository.insertOrderWithId(
            id = 3,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000326",
            status = OrderStatus.PROCESSING,
            totalAmount = 129.99,
            orderDate = (now - 1.days).toEpochMilliseconds(),
            trackingNumber = null
        )

        orderRepository.insertOrderWithId(
            id = 4,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000327",
            status = OrderStatus.PROCESSING,
            totalAmount = 129.99,
            orderDate = (now - 1.days).toEpochMilliseconds(),
            trackingNumber = null
        )

        orderRepository.insertOrderWithId(
            id = 5,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000328",
            status = OrderStatus.PROCESSING,
            totalAmount = 129.99,
            orderDate = (now - 1.days).toEpochMilliseconds(),
            trackingNumber = null
        )

        orderRepository.insertOrderWithId(
            id = 6,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000329",
            status = OrderStatus.PROCESSING,
            totalAmount = 129.99,
            orderDate = (now - 1.days).toEpochMilliseconds(),
            trackingNumber = null
        )

        // Order #000330 - SHIPPED (Test: Fail Address Change)
        // Belongs to John Doe (Customer 1)
        orderRepository.insertOrderWithId(
            id = 7,
            customerId = 1,
            shippingAddressId = 1,
            orderNumber = "#000330",
            status = OrderStatus.SHIPPED,
            totalAmount = 79.99,
            orderDate = (now - 3.days).toEpochMilliseconds(),
            trackingNumber = "TRK987654321"
        )

        // Order #000335 - DELIVERED (Jane Smith)
        orderRepository.insertOrderWithId(
            id = 8,
            customerId = 2,
            shippingAddressId = 3,
            orderNumber = "#000335",
            status = OrderStatus.DELIVERED,
            totalAmount = 199.98,
            orderDate = (now - 7.days).toEpochMilliseconds(),
            trackingNumber = "TRK111222333"
        )

        // Order #000340 - CANCELLED (Bob Johnson)
        orderRepository.insertOrderWithId(
            id = 9,
            customerId = 3,
            shippingAddressId = 4,
            orderNumber = "#000340",
            status = OrderStatus.CANCELLED,
            totalAmount = 49.99,
            orderDate = (now - 5.days).toEpochMilliseconds(),
            trackingNumber = null
        )
    }

    private suspend fun seedOrderItems() {
        // Order #000320 items (2x Urban Street Hoodie Navy/M)
        orderRepository.insertOrderItemWithId(
            id = 1,
            orderId = 1,
            variantId = 1, // USH-NAVY-M
            quantity = 2,
            unitPrice = 79.99
        )

        // Order #000325 items (1x Classic Denim Jacket Blue/M)
        orderRepository.insertOrderItemWithId(
            id = 2,
            orderId = 2,
            variantId = 5, // CDJ-BLUE-M
            quantity = 1,
            unitPrice = 129.99
        )

        // Order #000326 items (1x Classic Denim Jacket Blue/M)
        orderRepository.insertOrderItemWithId(
            id = 3,
            orderId = 3,
            variantId = 5, // CDJ-BLUE-M
            quantity = 1,
            unitPrice = 129.99
        )

        // Order #000327 items (1x Classic Denim Jacket Blue/M)
        orderRepository.insertOrderItemWithId(
            id = 4,
            orderId = 4,
            variantId = 5, // CDJ-BLUE-M
            quantity = 1,
            unitPrice = 129.99
        )

        // Order #000328 items (1x Classic Denim Jacket Blue/M)
        orderRepository.insertOrderItemWithId(
            id = 5,
            orderId = 5,
            variantId = 5, // CDJ-BLUE-M
            quantity = 1,
            unitPrice = 129.99
        )

        // Order #000329 items (1x Classic Denim Jacket Blue/M)
        orderRepository.insertOrderItemWithId(
            id = 6,
            orderId = 6,
            variantId = 5, // CDJ-BLUE-M
            quantity = 1,
            unitPrice = 129.99
        )


        // Order #000335 items (Jane's order - shoes + wallet)
        orderRepository.insertOrderItemWithId(
            id = 7,
            orderId = 8,
            variantId = 7, // SRS-WHT-42
            quantity = 1,
            unitPrice = 149.99
        )
        orderRepository.insertOrderItemWithId(
            id = 8,
            orderId = 8,
            variantId = 9, // LW-BRN
            quantity = 1,
            unitPrice = 49.99
        )

        // Order #000340 items (Bob's cancelled order)
        orderRepository.insertOrderItemWithId(
            id = 9,
            orderId = 9,
            variantId = 9, // LW-BRN
            quantity = 1,
            unitPrice = 49.99
        )
    }

    private suspend fun seedVouchers() {
        val now = Clock.System.now()

        // SAVE20 - Valid voucher (20% off, min spend $50)
        voucherRepository.insertVoucherWithId(
            id = 1,
            code = "SAVE20",
            discountPercent = 20,
            minSpend = 50.0,
            expiryDate = (now + 30.days).toEpochMilliseconds(),
            isActive = true
        )

        // EXPIRED10 - Expired voucher (10% off)
        voucherRepository.insertVoucherWithId(
            id = 2,
            code = "EXPIRED10",
            discountPercent = 10,
            minSpend = 0.0,
            expiryDate = (now - 7.days).toEpochMilliseconds(),
            isActive = true // Active but expired
        )

        // WELCOME15 - New customer voucher (15% off)
        voucherRepository.insertVoucherWithId(
            id = 3,
            code = "WELCOME15",
            discountPercent = 15,
            minSpend = 30.0,
            expiryDate = (now + 60.days).toEpochMilliseconds(),
            isActive = true
        )

        // INACTIVE25 - Deactivated voucher
        voucherRepository.insertVoucherWithId(
            id = 4,
            code = "INACTIVE25",
            discountPercent = 25,
            minSpend = 100.0,
            expiryDate = (now + 30.days).toEpochMilliseconds(),
            isActive = false
        )
    }
}
