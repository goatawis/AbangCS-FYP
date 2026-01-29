package org.example.mykmpapp.data.agent

import org.example.mykmpapp.data.ai.AIRepository
import org.example.mykmpapp.data.email.EmailService
import org.example.mykmpapp.data.repository.ecommerce.*

/**
 * Platform-specific factory for creating customer service agents.
 * Android uses the Koog-powered agent, other platforms use the legacy agent.
 */
expect fun createCustomerServiceAgent(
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
): ICustomerServiceAgent
