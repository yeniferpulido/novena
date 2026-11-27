package com.example.novena_lyn.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.novena_lyn.data.model.CornerCategory
import com.example.novena_lyn.data.model.DecorationItem
import com.example.novena_lyn.data.model.FeastFoodItem
import com.example.novena_lyn.data.model.User
import com.example.novena_lyn.data.repository.AuthRepository
import com.example.novena_lyn.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CornerUiState(
    val selectedCategory: CornerCategory = CornerCategory.ARBOL,
    val feedbackMessage: String? = null
)

class CornerViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = authRepository.currentUser
    val decorations: StateFlow<List<DecorationItem>> = userRepository.decorations
    val feastItems: StateFlow<List<FeastFoodItem>> = userRepository.feastItems

    private val _uiState = MutableStateFlow(CornerUiState())
    val uiState: StateFlow<CornerUiState> = _uiState.asStateFlow()

    fun selectCategory(category: CornerCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category, feedbackMessage = null)
    }

    fun unlockOrToggleDecoration(item: DecorationItem) {
        if (item.isUnlocked) {
            userRepository.togglePlacement(item.id)
            val action = if (item.isPlaced) "guardaste" else "colocaste"
            _uiState.value = _uiState.value.copy(feedbackMessage = "¡Ya $action ${item.name} en tu rincón!")
        } else {
            val success = userRepository.unlockDecoration(item)
            if (success) {
                _uiState.value = _uiState.value.copy(feedbackMessage = "¡Desbloqueaste ${item.name}! Se colocó en tu rincón.")
            } else {
                _uiState.value = _uiState.value.copy(feedbackMessage = "Puntos insuficientes. ¡Juega aguinaldos o reza la novena para ganar más puntos!")
            }
        }
    }

    fun shareFood(item: FeastFoodItem) {
        val success = userRepository.shareFeastItem(item)
        if (success) {
            _uiState.value = _uiState.value.copy(feedbackMessage = "¡Serviste ${item.name} en la mesa navideña!")
        } else {
            _uiState.value = _uiState.value.copy(feedbackMessage = "No tienes suficientes puntos para compartir este plato.")
        }
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }
}
