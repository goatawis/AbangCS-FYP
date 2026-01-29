package org.example.mykmpapp.di

import org.example.mykmpapp.data.agent.ICustomerServiceAgent
import org.example.mykmpapp.data.agent.createCustomerServiceAgent
import org.example.mykmpapp.data.ai.AIRepository
import org.example.mykmpapp.data.ai.AIRepositoryImpl
import org.example.mykmpapp.data.database.DatabaseManager
import org.example.mykmpapp.data.repository.ConversationRepository
import org.example.mykmpapp.data.repository.MessageRepository
import org.example.mykmpapp.data.repository.UserRepository
import org.example.mykmpapp.data.repository.auth.AuthRepository
import org.example.mykmpapp.data.repository.ecommerce.EcommerceCustomerRepository
import org.example.mykmpapp.data.repository.ecommerce.AddressRepository
import org.example.mykmpapp.data.repository.ecommerce.OrderRepository
import org.example.mykmpapp.data.repository.ecommerce.ProductRepository
import org.example.mykmpapp.data.repository.ecommerce.VoucherRepository
import org.example.mykmpapp.data.repository.ecommerce.ReturnRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreInventoryRepository
import org.example.mykmpapp.data.repository.LlmPreferencesRepository
import org.example.mykmpapp.data.services.TaskExtractor
import org.example.mykmpapp.data.services.DataCleanupService
import org.example.mykmpapp.viewmodel.AuthViewModel
import org.example.mykmpapp.data.email.EmailService
import org.example.mykmpapp.data.email.EmailServiceFactory

/**
 * Simple dependency injection container for the application.
 *
 * Provides access to repositories and other dependencies throughout the app.
 */
object AppContainer {

    private var _databaseManager: DatabaseManager? = null
    private var _aiRepository: AIRepository? = null
    private var _taskExtractor: TaskExtractor? = null
    private var _authRepository: AuthRepository? = null
    private var _authViewModel: AuthViewModel? = null
    private var _customerServiceAgent: ICustomerServiceAgent? = null
    private var _llmPreferencesRepository: LlmPreferencesRepository? = null
    private var _emailService: EmailService? = null
    private var _dataCleanupService: DataCleanupService? = null

    /**
     * Initializes the container with the database manager and auth repository.
     * Should be called during app initialization.
     */
    fun initialize(
        databaseManager: DatabaseManager,
        authRepository: AuthRepository
    ) {
        _databaseManager = databaseManager
        _llmPreferencesRepository = LlmPreferencesRepository()
        _aiRepository = AIRepositoryImpl(llmPreferencesRepository = _llmPreferencesRepository)
        _authRepository = authRepository
        _authViewModel = AuthViewModel(authRepository = authRepository)
        _taskExtractor = TaskExtractor(
            aiRepository = aiRepository
        )
        _emailService = EmailServiceFactory.create()
        _customerServiceAgent = createCustomerServiceAgent(
            customerRepository = ecommerceCustomerRepository,
            orderRepository = orderRepository,
            productRepository = productRepository,
            voucherRepository = voucherRepository,
            returnRepository = returnRepository,
            addressRepository = addressRepository,
            storeRepository = storeRepository,
            storeInventoryRepository = storeInventoryRepository,
            emailService = emailService,
            aiRepository = aiRepository
        )
    }

    /**
     * Gets the database manager instance.
     */
    val databaseManager: DatabaseManager
        get() = _databaseManager ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Gets the conversation repository.
     */
    val conversationRepository: ConversationRepository
        get() = databaseManager.conversationRepository

    /**
     * Gets the message repository.
     */
    val messageRepository: MessageRepository
        get() = databaseManager.messageRepository

    /**
     * Gets the user repository.
     */
    val userRepository: UserRepository
        get() = databaseManager.userRepository

    /**
     * Gets the AI repository.
     */
    val aiRepository: AIRepository
        get() = _aiRepository ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Gets the task extractor service.
     */
    val taskExtractor: TaskExtractor
        get() = _taskExtractor ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Gets the auth repository.
     */
    val authRepository: AuthRepository
        get() = _authRepository ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Gets the auth view model.
     */
    val authViewModel: AuthViewModel
        get() = _authViewModel ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Gets the LLM preferences repository.
     */
    val llmPreferencesRepository: LlmPreferencesRepository
        get() = _llmPreferencesRepository ?: throw IllegalStateException("AppContainer not initialized")

    // E-commerce repositories
    /**
     * Gets the e-commerce customer repository.
     */
    val ecommerceCustomerRepository: EcommerceCustomerRepository
        get() = databaseManager.ecommerceCustomerRepository

    /**
     * Gets the address repository.
     */
    val addressRepository: AddressRepository
        get() = databaseManager.addressRepository

    /**
     * Gets the order repository.
     */
    val orderRepository: OrderRepository
        get() = databaseManager.orderRepository

    /**
     * Gets the product repository.
     */
    val productRepository: ProductRepository
        get() = databaseManager.productRepository

    /**
     * Gets the voucher repository.
     */
    val voucherRepository: VoucherRepository
        get() = databaseManager.voucherRepository

    /**
     * Gets the return repository.
     */
    val returnRepository: ReturnRepository
        get() = databaseManager.returnRepository

    /**
     * Gets the store repository.
     */
    val storeRepository: StoreRepository
        get() = databaseManager.storeRepository

    /**
     * Gets the store inventory repository.
     */
    val storeInventoryRepository: StoreInventoryRepository
        get() = databaseManager.storeInventoryRepository

    /**
     * Gets the customer service agent.
     */
    val customerServiceAgent: ICustomerServiceAgent
        get() = _customerServiceAgent ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Gets the email service.
     */
    val emailService: EmailService
        get() = _emailService ?: throw IllegalStateException("AppContainer not initialized")

    /**
     * Initializes the data cleanup service.
     * This must be called after AppContainer.initialize() from MainActivity.
     *
     * @param service Platform-specific implementation of DataCleanupService
     */
    fun initializeCleanupService(service: DataCleanupService) {
        _dataCleanupService = service
    }

    /**
     * Gets the data cleanup service.
     */
    val dataCleanupService: DataCleanupService
        get() = _dataCleanupService ?: throw IllegalStateException(
            "Data cleanup service not initialized. Call initializeCleanupService() first."
        )
}