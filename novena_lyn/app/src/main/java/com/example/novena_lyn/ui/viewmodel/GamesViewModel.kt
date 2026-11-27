package com.example.novena_lyn.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.novena_lyn.data.model.GamesCatalog
import com.example.novena_lyn.data.model.TriviaQuestion
import com.example.novena_lyn.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class GamesUiState(
    // Trivia
    val triviaQuestions: List<TriviaQuestion> = GamesCatalog.TRIVIA_QUESTIONS,
    val currentTriviaIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val triviaScore: Int = 0,
    val isTriviaAnswerSubmitted: Boolean = false,
    val isTriviaFinished: Boolean = false,

    // Bingo
    val bingoCard: List<String> = GamesCatalog.BINGO_FIGURES.shuffled().take(9),
    val markedFigures: Set<String> = emptySet(),
    val calledFigures: List<String> = emptyList(),
    val lastCalledFigure: String? = null,
    val isBingoWon: Boolean = false,

    // Aguinaldos en vivo (Tres Pies, Pajita en Boca, Dar y No Recibir)
    val scorePlayer1: Int = 0,
    val scorePlayer2: Int = 0,
    val lastAguinaldoAction: String = "¡Empieza el duelo de aguinaldos!"
)

class GamesViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GamesUiState())
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    // --- TRIVIA ---
    fun selectTriviaOption(index: Int) {
        if (_uiState.value.isTriviaAnswerSubmitted) return
        _uiState.value = _uiState.value.copy(selectedOptionIndex = index)
    }

    fun submitTriviaAnswer() {
        val current = _uiState.value
        val selected = current.selectedOptionIndex ?: return
        if (current.isTriviaAnswerSubmitted) return

        val question = current.triviaQuestions[current.currentTriviaIndex]
        val isCorrect = (selected == question.correctIndex)
        val newScore = if (isCorrect) current.triviaScore + 20 else current.triviaScore

        if (isCorrect) {
            authRepository.updatePoints(20)
        }

        _uiState.value = current.copy(
            triviaScore = newScore,
            isTriviaAnswerSubmitted = true
        )
    }

    fun nextTriviaQuestion() {
        val current = _uiState.value
        if (current.currentTriviaIndex < current.triviaQuestions.size - 1) {
            _uiState.value = current.copy(
                currentTriviaIndex = current.currentTriviaIndex + 1,
                selectedOptionIndex = null,
                isTriviaAnswerSubmitted = false
            )
        } else {
            _uiState.value = current.copy(isTriviaFinished = true)
        }
    }

    fun restartTrivia() {
        _uiState.value = _uiState.value.copy(
            currentTriviaIndex = 0,
            selectedOptionIndex = null,
            triviaScore = 0,
            isTriviaAnswerSubmitted = false,
            isTriviaFinished = false
        )
    }

    // --- BINGO NAVIDEÑO ---
    fun callNextBingoFigure() {
        val current = _uiState.value
        val remaining = GamesCatalog.BINGO_FIGURES.filterNot { current.calledFigures.contains(it) }
        if (remaining.isEmpty()) return

        val nextFigure = remaining[Random.nextInt(remaining.size)]
        val updatedCalled = current.calledFigures + nextFigure

        _uiState.value = current.copy(
            calledFigures = updatedCalled,
            lastCalledFigure = nextFigure
        )
    }

    fun toggleBingoMark(figure: String) {
        val current = _uiState.value
        // Solo puede marcar si la figura ya fue cantada
        if (!current.calledFigures.contains(figure)) return

        val updated = current.markedFigures.toMutableSet()
        if (updated.contains(figure)) {
            updated.remove(figure)
        } else {
            updated.add(figure)
        }

        val won = updated.size == current.bingoCard.size
        if (won && !current.isBingoWon) {
            authRepository.updatePoints(100) // ¡Premio de Bingo!
        }

        _uiState.value = current.copy(
            markedFigures = updated,
            isBingoWon = won
        )
    }

    fun resetBingo() {
        _uiState.value = _uiState.value.copy(
            bingoCard = GamesCatalog.BINGO_FIGURES.shuffled().take(9),
            markedFigures = emptySet(),
            calledFigures = emptyList(),
            lastCalledFigure = null,
            isBingoWon = false
        )
    }

    // --- AGUINALDOS RÁPIDOS ---
    fun addPointAguinaldo(player: Int, gameName: String) {
        val current = _uiState.value
        if (player == 1) {
            val newScore = current.scorePlayer1 + 1
            authRepository.updatePoints(10)
            _uiState.value = current.copy(
                scorePlayer1 = newScore,
                lastAguinaldoAction = "¡Punto para ti en $gameName! (+10 pts)"
            )
        } else {
            val newScore = current.scorePlayer2 + 1
            _uiState.value = current.copy(
                scorePlayer2 = newScore,
                lastAguinaldoAction = "¡Punto para tu contrincante en $gameName!"
            )
        }
    }

    fun resetAguinaldoScores() {
        _uiState.value = _uiState.value.copy(
            scorePlayer1 = 0,
            scorePlayer2 = 0,
            lastAguinaldoAction = "Marcador reiniciado. ¡A jugar aguinaldos!"
        )
    }
}
