package org.example.mykmpapp.data.model.complaint

/**
 * Priority levels for customer complaints
 */
enum class ComplaintPriority(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent");

    companion object {
        fun fromDisplayName(name: String): ComplaintPriority {
            return entries.find { it.displayName.equals(name, ignoreCase = true) } ?: MEDIUM
        }
    }
}
