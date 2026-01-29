package org.example.mykmpapp.data.repository.ecommerce

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.example.mykmpapp.data.model.ecommerce.AddressType
import org.example.mykmpapp.data.model.ecommerce.CustomerAddress
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing customer address data.
 */
class AddressRepository(private val database: ChatDatabase) {

    /**
     * Gets an address by ID.
     */
    suspend fun getAddressById(id: Long): CustomerAddress? = withContext(Dispatchers.Default) {
        database.customerAddressQueries
            .selectAddressById(id)
            .executeAsOneOrNull()
            ?.toAddress()
    }

    /**
     * Gets all addresses for a customer.
     */
    suspend fun getAddressesByCustomerId(customerId: Long): List<CustomerAddress> = withContext(Dispatchers.Default) {
        database.customerAddressQueries
            .selectAddressesByCustomerId(customerId)
            .executeAsList()
            .map { it.toAddress() }
    }

    /**
     * Gets the shipping address for a customer.
     */
    suspend fun getShippingAddress(customerId: Long): CustomerAddress? = withContext(Dispatchers.Default) {
        database.customerAddressQueries
            .selectShippingAddressByCustomerId(customerId)
            .executeAsOneOrNull()
            ?.toAddress()
    }

    /**
     * Gets the billing address for a customer.
     */
    suspend fun getBillingAddress(customerId: Long): CustomerAddress? = withContext(Dispatchers.Default) {
        database.customerAddressQueries
            .selectBillingAddressByCustomerId(customerId)
            .executeAsOneOrNull()
            ?.toAddress()
    }

    /**
     * Creates a new address and returns its ID.
     */
    suspend fun createAddress(
        customerId: Long,
        addressLine1: String,
        city: String,
        zipCode: String,
        addressType: AddressType
    ): Long = withContext(Dispatchers.Default) {
        database.customerAddressQueries.insertAddress(
            customer_id = customerId,
            address_line_1 = addressLine1,
            city = city,
            zip_code = zipCode,
            address_type = addressType.name
        )
        // Get the last inserted ID
        database.customerAddressQueries.transactionWithResult {
            database.customerAddressQueries.selectAddressesByCustomerId(customerId)
                .executeAsList()
                .maxByOrNull { it.id }?.id ?: 0L
        }
    }

    /**
     * Updates an address.
     */
    suspend fun updateAddress(
        id: Long,
        addressLine1: String,
        city: String,
        zipCode: String
    ) = withContext(Dispatchers.Default) {
        database.customerAddressQueries.updateAddress(
            address_line_1 = addressLine1,
            city = city,
            zip_code = zipCode,
            id = id
        )
    }

    /**
     * Inserts an address with specific ID (for seeding).
     */
    suspend fun insertAddressWithId(
        id: Long,
        customerId: Long,
        addressLine1: String,
        city: String,
        zipCode: String,
        addressType: AddressType
    ) = withContext(Dispatchers.Default) {
        database.customerAddressQueries.insertAddressWithId(
            id = id,
            customer_id = customerId,
            address_line_1 = addressLine1,
            city = city,
            zip_code = zipCode,
            address_type = addressType.name
        )
    }
}

/**
 * Extension function to convert database address to domain model.
 */
private fun org.example.mykmpapp.database.CustomerAddress.toAddress(): CustomerAddress {
    return CustomerAddress(
        id = id,
        customerId = customer_id,
        addressLine1 = address_line_1,
        city = city,
        zipCode = zip_code,
        addressType = try {
            AddressType.valueOf(address_type)
        } catch (e: IllegalArgumentException) {
            AddressType.SHIPPING
        }
    )
}
