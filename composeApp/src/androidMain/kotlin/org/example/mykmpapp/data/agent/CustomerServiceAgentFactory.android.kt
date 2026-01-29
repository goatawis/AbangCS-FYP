package org.example.mykmpapp.data.agent

import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.ai.AIRepository
import org.example.mykmpapp.data.email.EmailService
import org.example.mykmpapp.data.repository.ecommerce.*

/**
 * Android implementation that creates a Koog-powered customer service agent.
 */
actual fun createCustomerServiceAgent(
    customerRepository: EcommerceCustomerRepository,
    orderRepository: OrderRepository,
    productRepository: ProductRepository,
    voucherRepository: VoucherRepository,
    returnRepository: ReturnRepository,
    addressRepository: AddressRepository,
    storeRepository: StoreRepository,
    storeInventoryRepository: StoreInventoryRepository,
    emailService: EmailService,
    aiRepository: AIRepository
): ICustomerServiceAgent {
    // Return Koog-powered agent wrapped to implement the interface
    // Using Gemini 2.5 Flash Lite as the default model (supports chat completion + tool calling)
    return KoogCustomerServiceAgentWrapper(
        KoogCustomerServiceAgent(
            customerRepository = customerRepository,
            orderRepository = orderRepository,
            productRepository = productRepository,
            voucherRepository = voucherRepository,
            returnRepository = returnRepository,
            addressRepository = addressRepository,
            storeRepository = storeRepository,
            storeInventoryRepository = storeInventoryRepository,
            emailService = emailService,
            selectedModel = AIModel.GEMINI_2_5_FLASH_LITE
        )
    )
}

/**
 * Wrapper that adapts KoogCustomerServiceAgent to ICustomerServiceAgent interface.
 */
private class KoogCustomerServiceAgentWrapper(
    private val koogAgent: KoogCustomerServiceAgent
) : ICustomerServiceAgent {
    override val isCustomerIdentified: Boolean
        get() = koogAgent.isCustomerIdentified

    override val customerName: String?
        get() = koogAgent.customerName

    override val customerEmail: String?
        get() = koogAgent.customerEmail

    override fun resetSession() {
        koogAgent.resetSession()
    }

    override suspend fun identifyCustomer(email: String) = koogAgent.identifyCustomer(email)

    override suspend fun processMessage(
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message>
    ) = koogAgent.processMessage(userMessage, conversationHistory)

    override fun setModel(model: AIModel) {
        koogAgent.setModel(model)
    }
}
