package com.example.novena_lyn.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.novena_lyn.data.model.User
import com.example.novena_lyn.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    val currentUser: StateFlow<User?> = repository.currentUser

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Por favor ingresa correo y contraseña.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.signIn(email, pass)
            result.fold(
                onSuccess = {
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState(errorMessage = error.message ?: "Error al iniciar sesión.")
                }
            )
        }
    }

    fun register(name: String, email: String, pass: String, avatarId: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Por favor completa todos los campos.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.register(name, email, pass, avatarId)
            result.fold(
                onSuccess = {
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState(errorMessage = error.message ?: "Error al registrarse.")
                }
            )
        }
    }

    fun loginAsGuest(name: String, avatarId: String) {
        repository.loginAsGuest(name, avatarId)
        _uiState.value = AuthUiState(isSuccess = true)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun signOut() {
        repository.signOut()
    }
}
