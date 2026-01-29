package org.example.mykmpapp.data.repository.ecommerce

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.example.mykmpapp.data.model.ecommerce.Voucher
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing voucher/discount code data.
 */
class VoucherRepository(private val database: ChatDatabase) {

    /**
     * Gets a voucher by code (case-insensitive).
     */
    suspend fun getVoucherByCode(code: String): Voucher? = withContext(Dispatchers.Default) {
        database.voucherQueries
            .selectVoucherByCode(code)
            .executeAsOneOrNull()
            ?.toVoucher()
    }

    /**
     * Validates a voucher code.
     * Returns the voucher if valid (active and not expired), null otherwise.
     */
    suspend fun validateVoucher(code: String): Voucher? = withContext(Dispatchers.Default) {
        val currentTime = Clock.System.now().toEpochMilliseconds()
        database.voucherQueries
            .validateVoucher(code, currentTime)
            .executeAsOneOrNull()
            ?.toVoucher()
    }

    /**
     * Gets all active vouchers.
     */
    suspend fun getActiveVouchers(): List<Voucher> = withContext(Dispatchers.Default) {
        val currentTime = Clock.System.now().toEpochMilliseconds()
        database.voucherQueries
            .selectActiveVouchers(currentTime)
            .executeAsList()
            .map { it.toVoucher() }
    }

    /**
     * Gets all vouchers.
     */
    suspend fun getAllVouchers(): List<Voucher> = withContext(Dispatchers.Default) {
        database.voucherQueries
            .selectAllVouchers()
            .executeAsList()
            .map { it.toVoucher() }
    }

    /**
     * Inserts a voucher with specific ID (for seeding).
     */
    suspend fun insertVoucherWithId(
        id: Long,
        code: String,
        discountPercent: Int,
        minSpend: Double,
        expiryDate: Long,
        isActive: Boolean
    ) = withContext(Dispatchers.Default) {
        database.voucherQueries.insertVoucherWithId(
            id = id,
            code = code,
            discount_percent = discountPercent.toLong(),
            min_spend = minSpend,
            expiry_date = expiryDate,
            is_active = if (isActive) 1L else 0L
        )
    }

    /**
     * Deactivates a voucher.
     */
    suspend fun deactivateVoucher(id: Long) = withContext(Dispatchers.Default) {
        database.voucherQueries.deactivateVoucher(id)
    }
}

/**
 * Extension function to convert database voucher to domain model.
 */
private fun org.example.mykmpapp.database.Voucher.toVoucher(): Voucher {
    return Voucher(
        id = id,
        code = code,
        discountPercent = discount_percent.toInt(),
        minSpend = min_spend,
        expiryDate = Instant.fromEpochMilliseconds(expiry_date),
        isActive = is_active == 1L
    )
}
