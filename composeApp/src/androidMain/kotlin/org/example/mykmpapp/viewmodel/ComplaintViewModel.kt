package org.example.mykmpapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.mykmpapp.data.agents.ComplaintCategorizationAgent
import org.example.mykmpapp.data.model.complaint.Complaint
import org.example.mykmpapp.data.model.complaint.ComplaintInput
import org.example.mykmpapp.data.repository.ComplaintRepository
import java.util.UUID

/**
 * UI State for Complaint Submission
 */
sealed class ComplaintUiState {
    data object Idle : ComplaintUiState()
    data class Loading(val message: String = "Submitting complaint...") : ComplaintUiState()
    data class Success(val complaint: Complaint) : ComplaintUiState()
    data class Error(val message: String) : ComplaintUiState()
}

/**
 * ViewModel for Complaint Submission feature
 */
class ComplaintViewModel(
    private val repository: ComplaintRepository,
    private val categorizationAgent: ComplaintCategorizationAgent
) : ViewModel() {

    companion object {
        private const val TAG = "ComplaintViewModel"
    }

    private val _uiState = MutableStateFlow<ComplaintUiState>(ComplaintUiState.Idle)
    val uiState: StateFlow<ComplaintUiState> = _uiState.asStateFlow()

    // Input fields
    var customerName by mutableStateOf("")
        private set
    var contactNumber by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set

    // List of all complaints
    private val _complaints = MutableStateFlow<List<Complaint>>(emptyList())
    val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    init {
        loadComplaints()
    }

    /**
     * Load all complaints from database
     */
    fun loadComplaints() {
        viewModelScope.launch {
            try {
                _complaints.value = repository.getAllComplaints()
                Log.d(TAG, "Loaded ${_complaints.value.size} complaints")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load complaints: ${e.message}")
            }
        }
    }

    // Update functions for input fields
    fun updateCustomerName(value: String) {
        customerName = value
    }

    fun updateContactNumber(value: String) {
        contactNumber = value
    }

    fun updateDescription(value: String) {
        description = value
    }

    /**
     * Check if form is valid for submission
     */
    fun isFormValid(): Boolean {
        return customerName.isNotBlank() &&
                contactNumber.isNotBlank() &&
                description.isNotBlank()
    }

    /**
     * Submit a new complaint
     */
    fun submitComplaint() {
        if (!isFormValid()) {
            _uiState.value = ComplaintUiState.Error("Please fill in all required fields")
            return
        }

        viewModelScope.launch {
            _uiState.value = ComplaintUiState.Loading("Analyzing and submitting your complaint...")

            Log.i(TAG, "Submitting complaint...")
            Log.d(TAG, "Customer: $customerName")
            Log.d(TAG, "Contact: $contactNumber")
            Log.d(TAG, "Description: ${description.take(50)}...")

            // First, categorize the complaint using AI
            val categorizationResult = categorizationAgent.categorize(description)

            categorizationResult
                .onSuccess { categorization ->
                    Log.i(TAG, "AI categorization complete: ${categorization.category.displayName}, ${categorization.priority.displayName}")

                    // Create the complaint with AI-assigned category and priority
                    val complaint = Complaint(
                        id = UUID.randomUUID().toString(),
                        customerName = customerName.trim(),
                        contactNumber = contactNumber.trim(),
                        description = description.trim(),
                        category = categorization.category,
                        priority = categorization.priority,
                        createdAt = System.currentTimeMillis()
                    )

                    // Save to database
                    try {
                        repository.insertComplaint(complaint)
                        Log.i(TAG, "Complaint saved to database")

                        _uiState.value = ComplaintUiState.Success(complaint)

                        // Reload complaints list
                        loadComplaints()

                        // Clear inputs after successful submission
                        clearInputs()
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to save complaint: ${e.message}")
                        _uiState.value = ComplaintUiState.Error("Failed to save complaint: ${e.message}")
                    }
                }
                .onFailure { error ->
                    Log.e(TAG, "Failed to categorize complaint: ${error.message}")
                    _uiState.value = ComplaintUiState.Error(
                        "Failed to process complaint: ${error.message}"
                    )
                }
        }
    }

    /**
     * Reset to idle state
     */
    fun resetState() {
        _uiState.value = ComplaintUiState.Idle
    }

    /**
     * Clear all input fields
     */
    fun clearInputs() {
        customerName = ""
        contactNumber = ""
        description = ""
    }
}
