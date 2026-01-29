package org.example.mykmpapp.data.database

import org.example.mykmpapp.data.repository.ComplaintRepository
import org.example.mykmpapp.data.repository.ConversationRepository
import org.example.mykmpapp.data.repository.MessageRepository
import org.example.mykmpapp.data.repository.UserRepository
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.AddressRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository
import org.example.mykmpapp.data.repository.ecommerce.ProductRepository
import org.example.mykmpapp.data.repository.ecommerce.VoucherRepository
import org.example.mykmpapp.data.repository.ecommerce.ReturnRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreInventoryRepository
import org.example.mykmpapp.data.seeder.EcommerceDatabaseSeeder
import org.example.mykmpapp.data.seeder.StoreSeeder
import org.example.mykmpapp.database.ChatDatabase

/**
 * Central database manager that provides access to all repositories.
 *
 * This class manages the SQLDelight database instance and provides
 * convenient access to all repository classes for data operations.
 */
class DatabaseManager(driverFactory: DatabaseDriverFactory) {

    /**
     * The SQLDelight database instance.
     */
    val database: ChatDatabase = ChatDatabase(driverFactory.createDriver())

    /**
     * Repository for conversation operations.
     */
    val conversationRepository: ConversationRepository = ConversationRepository(database)

    /**
     * Repository for message operations.
     */
    val messageRepository: MessageRepository = MessageRepository(database)

    /**
     * Repository for user operations.
     */
    val userRepository: UserRepository = UserRepository(database)

    // E-commerce repositories
    /**
     * Repository for e-commerce customer operations.
     */
    val ecommerceCustomerRepository: EcommerceCustomerRepository = EcommerceCustomerRepository(database)

    /**
     * Repository for customer address operations.
     */
    val addressRepository: AddressRepository = AddressRepository(database)

    /**
     * Repository for order operations.
     */
    val orderRepository: OrderRepository = OrderRepository(database)

    /**
     * Repository for product operations.
     */
    val productRepository: ProductRepository = ProductRepository(database)

    /**
     * Repository for voucher operations.
     */
    val voucherRepository: VoucherRepository = VoucherRepository(database)

    /**
     * Repository for return operations.
     */
    val returnRepository: ReturnRepository = ReturnRepository(database)

    /**
     * Repository for store operations.
     */
    val storeRepository: StoreRepository = StoreRepository(database)

    /**
     * Repository for store inventory operations.
     */
    val storeInventoryRepository: StoreInventoryRepository = StoreInventoryRepository(database)

    /**
     * Repository for customer complaint operations.
     */
    val complaintRepository: ComplaintRepository = ComplaintRepository(database)

    /**
     * Database seeder for e-commerce test data.
     */
    val ecommerceDatabaseSeeder: EcommerceDatabaseSeeder = EcommerceDatabaseSeeder(
        customerRepository = ecommerceCustomerRepository,
        addressRepository = addressRepository,
        productRepository = productRepository,
        orderRepository = orderRepository,
        voucherRepository = voucherRepository
    )

    val storeSeeder: StoreSeeder = StoreSeeder(
        storeRepository = storeRepository,
        storeInventoryRepository = storeInventoryRepository
    )

    /**
     * Initializes the database with default data.
     * Should be called when the app starts.
     */
    suspend fun initialize() {
        // Initialize default users
        userRepository.initializeDefaultUsers()

        // Seed e-commerce data if needed
        ecommerceDatabaseSeeder.seedIfNeeded()

        storeSeeder.seedIfNeeded()
    }
    
    /**
     * Closes the database connection.
     * Should be called when the app is shutting down.
     */
    fun close() {
        // Note: SQLDelight database doesn't have a close method in newer versions
        // The driver handles connection management automatically
    }

    /**
     * Clears all data from all database tables.
     * Deletes are executed in reverse dependency order to respect foreign key constraints.
     *
     * This operation is performed within a transaction to ensure atomicity.
     * If any delete fails, the entire operation is rolled back.
     */
    suspend fun clearAllTables() {
        database.transaction {
            // Delete child tables first (those with foreign keys)
            database.messageQueries.deleteAllMessages()
            database.orderItemQueries.deleteAllOrderItems()
            database.storeInventoryQueries.deleteAllStoreInventory()
            database.productReturnQueries.deleteAllReturns()
            database.customerAddressQueries.deleteAllAddresses()
            database.complaintQueries.deleteAll()

            // Delete middle-tier tables
            database.conversationQueries.deleteAllConversations()
            database.ecommerceOrderQueries.deleteAllOrders()
            database.productVariantQueries.deleteAllVariants()

            // Delete base tables
            database.userQueries.deleteAllUsers()
            database.ecommerceCustomerQueries.deleteAllCustomers()
            database.productQueries.deleteAllProducts()
            database.voucherQueries.deleteAllVouchers()
            database.storeQueries.deleteAllStores()
            database.productCategoryQueries.deleteAllCategories()
        }
    }

    /**
     * Gets all attachment file paths from the Message table.
     * Used to identify files that need to be deleted from disk.
     *
     * @return List of file paths for all message attachments
     */
    suspend fun getAllAttachmentPaths(): List<String> {
        return database.messageQueries.selectAllAttachmentPaths()
            .executeAsList()
            .filterNotNull()
    }
}