package org.example.mykmpapp.data.repository

import org.example.mykmpapp.data.model.complaint.Complaint
import org.example.mykmpapp.data.model.complaint.ComplaintPriority
import org.example.mykmpapp.data.model.complaint.IssueCategory
import org.example.mykmpapp.database.ChatDatabase

/**
 * Repository for managing customer complaints
 */
class ComplaintRepository(private val database: ChatDatabase) {

    private val queries = database.complaintQueries

    /**
     * Get all complaints ordered by creation date (newest first)
     */
    fun getAllComplaints(): List<Complaint> {
        return queries.selectAll().executeAsList().map { it.toComplaint() }
    }

    /**
     * Get a complaint by its ID
     */
    fun getComplaintById(id: String): Complaint? {
        return queries.selectById(id).executeAsOneOrNull()?.toComplaint()
    }

    /**
     * Insert a new complaint
     */
    fun insertComplaint(complaint: Complaint) {
        queries.insert(
            id = complaint.id,
            customerName = complaint.customerName,
            contactNumber = complaint.contactNumber,
            description = complaint.description,
            category = complaint.category.displayName,
            priority = complaint.priority.displayName,
            createdAt = complaint.createdAt
        )
    }

    /**
     * Delete all complaints
     */
    fun deleteAllComplaints() {
        queries.deleteAll()
    }

    /**
     * Get count of all complaints
     */
    fun getComplaintCount(): Int {
        return queries.selectAll().executeAsList().size
    }

    /**
     * Extension function to convert database entity to domain model
     */
    private fun org.example.mykmpapp.database.Complaint.toComplaint(): Complaint {
        return Complaint(
            id = this.id,
            customerName = this.customerName,
            contactNumber = this.contactNumber,
            description = this.description,
            category = IssueCategory.fromDisplayName(this.category),
            priority = ComplaintPriority.fromDisplayName(this.priority),
            createdAt = this.createdAt
        )
    }
}
