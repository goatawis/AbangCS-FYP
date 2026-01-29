package org.example.mykmpapp.data.email

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.example.mykmpapp.data.ai.AIConfig
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

/**
 * Android implementation of EmailService using Gmail SMTP.
 * Uses JavaMail API to send emails via smtp.gmail.com.
 */
class EmailServiceImpl : EmailService {

    private companion object {
        const val TAG = "EmailService"
        const val SMTP_HOST = "smtp.gmail.com"
        const val SMTP_PORT = "587"
    }

    override suspend fun sendAddressUpdateConfirmation(
        customerEmail: String,
        orderNumber: String,
        street: String,
        city: String,
        postcode: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Validate credentials
            if (AIConfig.GMAIL_SMTP_USERNAME.isBlank() ||
                AIConfig.GMAIL_SMTP_APP_PASSWORD.isBlank()) {
                Log.w(TAG, "Gmail SMTP credentials not configured")
                return@withContext false
            }

            // Configure SMTP properties
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", SMTP_HOST)
                put("mail.smtp.port", SMTP_PORT)
            }

            // Create session with authentication
            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(
                        AIConfig.GMAIL_SMTP_USERNAME,
                        AIConfig.GMAIL_SMTP_APP_PASSWORD
                    )
                }
            })

            // Build email message
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(AIConfig.GMAIL_SMTP_USERNAME))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(customerEmail))
                subject = "Shipping Address Updated - Order $orderNumber"
                setText(buildEmailBody(orderNumber, street, city, postcode))
            }

            // Send email
            Transport.send(message)
            Log.i(TAG, "✓ Confirmation email sent successfully to $customerEmail")
            true

        } catch (e: MessagingException) {
            Log.e(TAG, "Failed to send email via SMTP", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error sending email", e)
            false
        }
    }

    override suspend fun sendReturnConfirmation(
        customerEmail: String,
        customerName: String,
        orderNumber: String,
        returnId: Long,
        returnReason: String,
        storeName: String,
        storeAddressLine1: String,
        storeCity: String,
        storeState: String,
        storeZipCode: String,
        storePhoneNumber: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Validate credentials
            if (AIConfig.GMAIL_SMTP_USERNAME.isBlank() ||
                AIConfig.GMAIL_SMTP_APP_PASSWORD.isBlank()) {
                Log.w(TAG, "Gmail SMTP credentials not configured")
                return@withContext false
            }

            // Configure SMTP
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", SMTP_HOST)
                put("mail.smtp.port", SMTP_PORT)
            }

            // Create session
            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(
                        AIConfig.GMAIL_SMTP_USERNAME,
                        AIConfig.GMAIL_SMTP_APP_PASSWORD
                    )
                }
            })

            // Build message
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(AIConfig.GMAIL_SMTP_USERNAME))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(customerEmail))
                subject = "Return Request Confirmed - Order $orderNumber"
                setText(buildReturnConfirmationEmailBody(
                    customerName, orderNumber, returnId, returnReason,
                    storeName, storeAddressLine1, storeCity, storeState,
                    storeZipCode, storePhoneNumber
                ))
            }

            // Send
            Transport.send(message)
            Log.i(TAG, "✓ Return confirmation email sent to $customerEmail")
            true

        } catch (e: MessagingException) {
            Log.e(TAG, "Failed to send return confirmation email", e)
            false
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error sending return confirmation", e)
            false
        }
    }

    /**
     * Builds professional email body for address update confirmation.
     */
    private fun buildEmailBody(
        orderNumber: String,
        street: String,
        city: String,
        postcode: String
    ): String = """
        Hello,

        This email confirms that the shipping address for your order has been successfully updated.

        Order Number: $orderNumber
        New Shipping Address:
          $street
          $city, $postcode

        Your order will be shipped to this new address. If you did not request this change or if the address is incorrect, please contact our customer service team immediately.

        Thank you for shopping with us!

        Best regards,
        Customer Service Team

        ---
        This is an automated message. Please do not reply to this email.
    """.trimIndent()

    /**
     * Builds professional email body for return confirmation.
     */
    private fun buildReturnConfirmationEmailBody(
        customerName: String,
        orderNumber: String,
        returnId: Long,
        returnReason: String,
        storeName: String,
        storeAddressLine1: String,
        storeCity: String,
        storeState: String,
        storeZipCode: String,
        storePhoneNumber: String
    ): String = """
        Hello $customerName,

        Your return request has been received and is being processed.

        RETURN DETAILS:
        - Return ID: #$returnId
        - Order Number: $orderNumber
        - Reason: $returnReason

        RETURN SHIPPING ADDRESS:
        Please ship your return to:

        $storeName
        $storeAddressLine1
        $storeCity, $storeState $storeZipCode

        RETURN INSTRUCTIONS:
        1. Securely package the item(s) in original packaging if possible
        2. Include a note with your Return ID (#$returnId) and Order Number ($orderNumber)
        3. Ship the package to the address above
        4. We recommend using a trackable shipping method
        5. You are responsible for return shipping costs

        Once we receive your return, our team will inspect it and process your refund within 5-7 business days.

        QUESTIONS?
        Contact us at $storePhoneNumber and reference Return ID #$returnId

        Thank you for shopping with us!

        Best regards,
        Customer Service Team

        ---
        This is an automated message. Please do not reply to this email.
    """.trimIndent()
}

/**
 * Android implementation of EmailServiceFactory.
 */
actual object EmailServiceFactory {
    actual fun create(): EmailService = EmailServiceImpl()
}
