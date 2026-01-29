package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import org.example.mykmpapp.data.repository.ecommerce.VoucherRepository
import kotlinx.datetime.Clock

/**
 * Tools for validating and checking discount voucher codes.
 */
@LLMDescription("Tools for validating and checking discount voucher codes.")
class VoucherToolSet(
    private val voucherRepository: VoucherRepository
) : ToolSet {

    @Tool
    @LLMDescription("Validate a discount voucher code. Returns whether the code is valid and its discount details.")
    suspend fun validateVoucherCode(
        @LLMDescription("The voucher code to validate (case-insensitive)") code: String
    ): String {
        val voucher = voucherRepository.getVoucherByCode(code.trim().uppercase())
            ?: return "Voucher code '$code' not found. Please check the code and try again."

        val currentTime = Clock.System.now()
        val isValid = voucher.isValid(currentTime)
        val validationMessage = voucher.getValidationMessage(currentTime)

        return buildString {
            appendLine("Voucher Code: ${voucher.code}")
            appendLine("Valid: ${if (isValid) "Yes" else "No"}")
            if (isValid) {
                appendLine("Discount: ${voucher.discountPercent}% off")
                if (voucher.minSpend > 0) {
                    appendLine("Minimum Spend: $${String.format("%.2f", voucher.minSpend)}")
                }
                appendLine("Expires: ${formatDate(voucher.expiryDate.toEpochMilliseconds())}")
            } else {
                appendLine("Reason: $validationMessage")
            }
        }
    }

    @Tool
    @LLMDescription("Get a list of currently active voucher codes available for customers.")
    suspend fun getActiveVouchers(): String {
        val vouchers = voucherRepository.getActiveVouchers()
        return if (vouchers.isEmpty()) {
            "No active voucher codes are currently available."
        } else {
            buildString {
                appendLine("Available Voucher Codes:")
                vouchers.forEach { v ->
                    appendLine("- ${v.code}: ${v.discountPercent}% off${if (v.minSpend > 0) " (min spend: $${String.format("%.2f", v.minSpend)})" else ""}")
                    appendLine("  Valid until: ${formatDate(v.expiryDate.toEpochMilliseconds())}")
                }
            }
        }
    }

    private fun formatDate(epochMillis: Long): String {
        val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(epochMillis)
        return instant.toString().substringBefore('T')  // Simple ISO date format (YYYY-MM-DD)
    }
}
