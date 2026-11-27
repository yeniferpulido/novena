package com.example.novena_lyn.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.novena_lyn.data.model.NovenaData
import com.example.novena_lyn.data.model.NovenaSection
import com.example.novena_lyn.data.model.Villancico
import com.example.novena_lyn.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NovenaUiState(
    val currentDay: Int = 1,
    val currentSectionIndex: Int = 0,
    val sections: List<NovenaSection> = NovenaData.getSectionsForDay(1),
    val villancicos: List<Villancico> = NovenaData.VILLANCICOS,
    val selectedVillancicoIndex: Int = 0,
    val rhythmCount: Int = 0,
    val lastRhythmInstrument: String = "🪇",
    val isCompletedForDay: Boolean = false
)

class NovenaViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NovenaUiState())
    val uiState: StateFlow<NovenaUiState> = _uiState.asStateFlow()

    fun selectDay(day: Int) {
        val boundedDay = day.coerceIn(1, 9)
        _uiState.value = _uiState.value.copy(
            currentDay = boundedDay,
            currentSectionIndex = 0,
            sections = NovenaData.getSectionsForDay(boundedDay),
            isCompletedForDay = false
        )
    }

    fun nextSection() {
        val current = _uiState.value
        if (current.currentSectionIndex < current.sections.size - 1) {
            _uiState.value = current.copy(currentSectionIndex = current.currentSectionIndex + 1)
        } else {
            // Completó la novena del día
            if (!current.isCompletedForDay) {
                authRepository.updatePoints(50) // Premio de 50 puntos por rezar la novena
                _uiState.value = current.copy(isCompletedForDay = true)
            }
        }
    }

    fun previousSection() {
        val current = _uiState.value
        if (current.currentSectionIndex > 0) {
            _uiState.value = current.copy(currentSectionIndex = current.currentSectionIndex - 1)
        }
    }

    fun selectSection(index: Int) {
        val current = _uiState.value
        if (index in current.sections.indices) {
            _uiState.value = current.copy(currentSectionIndex = index)
        }
    }

    fun selectVillancico(index: Int) {
        if (index in _uiState.value.villancicos.indices) {
            _uiState.value = _uiState.value.copy(selectedVillancicoIndex = index)
        }
    }

    fun tapRhythmInstrument(instrumentEmoji: String) {
        val newCount = _uiState.value.rhythmCount + 1
        _uiState.value = _uiState.value.copy(
            rhythmCount = newCount,
            lastRhythmInstrument = instrumentEmoji
        )
        // Cada 10 toques festivos, gana 5 puntos navideños
        if (newCount % 10 == 0) {
            authRepository.updatePoints(5)
        }
    }
}
