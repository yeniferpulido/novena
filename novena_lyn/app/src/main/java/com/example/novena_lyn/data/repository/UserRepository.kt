package com.example.novena_lyn.data.repository

import com.example.novena_lyn.data.model.DecorationItem
import com.example.novena_lyn.data.model.FeastFoodItem
import com.example.novena_lyn.data.model.HolidayCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserRepository(private val authRepository: AuthRepository) {
    private val _decorations = MutableStateFlow<List<DecorationItem>>(HolidayCatalog.DECORATIONS)
    val decorations: StateFlow<List<DecorationItem>> = _decorations.asStateFlow()

    private val _feastItems = MutableStateFlow<List<FeastFoodItem>>(HolidayCatalog.FEAST_ITEMS)
    val feastItems: StateFlow<List<FeastFoodItem>> = _feastItems.asStateFlow()

    fun unlockDecoration(item: DecorationItem): Boolean {
        val currentUser = authRepository.currentUser.value ?: return false
        if (currentUser.points < item.pointsCost) return false

        authRepository.updatePoints(-item.pointsCost)
        val updated = _decorations.value.map {
            if (it.id == item.id) it.copy(isUnlocked = true, isPlaced = true) else it
        }
        _decorations.value = updated
        return true
    }

    fun togglePlacement(itemId: String) {
        val updated = _decorations.value.map {
            if (it.id == itemId && it.isUnlocked) it.copy(isPlaced = !it.isPlaced) else it
        }
        _decorations.value = updated
    }

    fun shareFeastItem(item: FeastFoodItem): Boolean {
        val currentUser = authRepository.currentUser.value ?: return false
        if (currentUser.points < item.pointsCost) return false

        authRepository.updatePoints(-item.pointsCost)
        val updated = _feastItems.value.map {
            if (it.id == item.id) it.copy(quantityShared = it.quantityShared + 1) else it
        }
        _feastItems.value = updated
        return true
    }
}
