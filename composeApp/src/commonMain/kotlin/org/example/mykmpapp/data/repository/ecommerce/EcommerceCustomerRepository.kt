package org.example.mykmpapp.data.repository.ecommerce

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import org.example.mykmpapp.data.model.ecommerce.EcommerceCustomer
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing e-commerce customer data.
 */
class EcommerceCustomerRepository(private val database: ChatDatabase) {

    /**
     * Gets a customer by their email address (case-insensitive).
     */
    suspend fun getCustomerByEmail(email: String): EcommerceCustomer? = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries
            .selectCustomerByEmail(email)
            .executeAsOneOrNull()
            ?.toCustomer()
    }

    /**
     * Gets a customer by ID.
     */
    suspend fun getCustomerById(id: Long): EcommerceCustomer? = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries
            .selectCustomerById(id)
            .executeAsOneOrNull()
            ?.toCustomer()
    }

    /**
     * Checks if a customer exists by email.
     */
    suspend fun customerExists(email: String): Boolean = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries
            .customerExistsByEmail(email)
            .executeAsOne()
    }

    /**
     * Gets all customers.
     */
    suspend fun getAllCustomers(): List<EcommerceCustomer> = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries
            .selectAllCustomers()
            .executeAsList()
            .map { it.toCustomer() }
    }

    /**
     * Inserts a new customer.
     */
    suspend fun insertCustomer(
        fullName: String,
        email: String,
        phoneNumber: String?,
        createdAt: Long
    ) = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries.insertCustomer(
            full_name = fullName,
            email = email,
            phone_number = phoneNumber,
            created_at = createdAt
        )
    }

    /**
     * Inserts a customer with a specific ID (for seeding).
     */
    suspend fun insertCustomerWithId(
        id: Long,
        fullName: String,
        email: String,
        phoneNumber: String?,
        createdAt: Long
    ) = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries.insertCustomerWithId(
            id = id,
            full_name = fullName,
            email = email,
            phone_number = phoneNumber,
            created_at = createdAt
        )
    }

    /**
     * Gets the count of customers.
     */
    suspend fun getCustomerCount(): Long = withContext(Dispatchers.Default) {
        database.ecommerceCustomerQueries.countCustomers().executeAsOne()
    }
}

/**
 * Extension function to convert database customer to domain model.
 */
private fun org.example.mykmpapp.database.EcommerceCustomer.toCustomer(): EcommerceCustomer {
    return EcommerceCustomer(
        id = id,
        fullName = full_name,
        email = email,
        phoneNumber = phone_number,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
