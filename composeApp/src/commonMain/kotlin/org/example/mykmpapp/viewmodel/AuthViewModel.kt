package org.example.mykmpapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.mykmpapp.data.model.AuthState
import org.example.mykmpapp.data.repository.auth.AuthRepository

/**
 * ViewModel for handling authentication logic with Firebase Auth.
 * Supports Google Sign-In and Anonymous/Guest login.
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) {
    private val viewModelScope = CoroutineScope(Dispatchers.Main)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Google Sign-In state
    var isGoogleSignInInProgress by mutableStateOf(false)
        private set

    init {
        // Observe auth state changes from repository
        viewModelScope.launch {
            authRepository.observeAuthState().collect { state ->
                _authState.value = state
            }
        }
    }

    /**
     * Initiates Google Sign-In flow.
     * This sets a flag that the UI can observe to trigger the Google Sign-In intent.
     */
    fun startGoogleSignIn() {
        isGoogleSignInInProgress = true
        _errorMessage.value = null
    }

    /**
     * Resets the Google Sign-In progress flag.
     * Call this after launching the Google Sign-In activity.
     */
    fun resetGoogleSignInProgress() {
        isGoogleSignInInProgress = false
    }

    /**
     * Handles the result from Google Sign-In activity.
     * This is called from the UI after receiving the activity result.
     *
     * @param success Whether the sign-in was successful
     * @param errorMsg Error message if sign-in failed
     */
    fun handleGoogleSignInResult(success: Boolean, errorMsg: String? = null) {
        isGoogleSignInInProgress = false
        if (!success) {
            _errorMessage.value = errorMsg ?: "Google Sign-In failed"
        }
    }

    /**
     * Signs in anonymously (guest mode).
     */
    fun signInAsGuest() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            authRepository.signInAnonymously()
                .onSuccess { user ->
                    // AuthState will be updated via observeAuthState flow
                    _isLoading.value = false
                }
                .onFailure { error ->
                    _errorMessage.value = error.message ?: "Failed to sign in as guest"
                    _isLoading.value = false
                }
        }
    }

    /**
     * Signs out the current user.
     */
    fun signOut() {
        viewModelScope.launch {
            _isLoading.value = true
            authRepository.signOut()
            _isLoading.value = false
        }
    }

    /**
     * Clears the current error message.
     */
    fun clearError() {
        _errorMessage.value = null
    }
}
