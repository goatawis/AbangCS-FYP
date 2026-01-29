package org.example.mykmpapp.data.model.complaint

/**
 * Data class representing a customer complaint
 */
data class Complaint(
    val id: String,
    val customerName: String,
    val contactNumber: String,
    val description: String,
    val category: IssueCategory,
    val priority: ComplaintPriority,
    val createdAt: Long
)

/**
 * Input data for submitting a new complaint (before AI categorization)
 */
data class ComplaintInput(
    val customerName: String,
    val contactNumber: String,
    val description: String
)
