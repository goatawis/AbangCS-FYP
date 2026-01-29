package org.example.mykmpapp.data.agent

/**
 * Types of customer service inquiries.
 * Each type has a specific prompt template to guide the agent.
 */
enum class InquiryType {
    ORDER_STATUS,
    RETURNS,
    REFUNDS,
    ADDRESS_UPDATE,
    GENERAL
}
