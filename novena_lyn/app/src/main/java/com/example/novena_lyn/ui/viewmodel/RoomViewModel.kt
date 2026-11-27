package com.example.novena_lyn.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.novena_lyn.data.model.Room
import com.example.novena_lyn.data.model.User
import com.example.novena_lyn.data.repository.AuthRepository
import com.example.novena_lyn.data.repository.RoomRepository
import com.example.novena_lyn.data.service.LiveKitAudioService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RoomUiState(
    val isLoading: Boolean = false,
    val currentRoom: Room? = null,
    val errorMessage: String? = null,
    val isMicMuted: Boolean = false,
    val isAudioConnected: Boolean = false,
    val audioStatus: String = "Listo para conectar"
)

class RoomViewModel(
    private val roomRepository: RoomRepository,
    private val authRepository: AuthRepository,
    private val audioService: LiveKitAudioService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoomUiState())
    val uiState: StateFlow<RoomUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<User?> = authRepository.currentUser
    val activeSpeakers: StateFlow<Set<String>> = audioService.activeSpeakers

    private var roomSubscriptionJob: Job? = null

    init {
        viewModelScope.launch {
            audioService.isConnected.collect { connected ->
                _uiState.value = _uiState.value.copy(isAudioConnected = connected)
            }
        }
        viewModelScope.launch {
            audioService.isMicrophoneMuted.collect { muted ->
                _uiState.value = _uiState.value.copy(isMicMuted = muted)
            }
        }
        viewModelScope.launch {
            audioService.audioStatusMessage.collect { status ->
                _uiState.value = _uiState.value.copy(audioStatus = status)
            }
        }
    }

    fun createRoom(name: String, day: Int, onCreated: (String) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = roomRepository.createRoom(name, user, day)
            result.fold(
                onSuccess = { room ->
                    _uiState.value = _uiState.value.copy(isLoading = false, currentRoom = room)
                    observeRoom(room.id)
                    connectAudio(room, user)
                    onCreated(room.id)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    fun joinRoom(code: String, onJoined: (String) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = roomRepository.joinRoomByCode(code, user)
            result.fold(
                onSuccess = { room ->
                    _uiState.value = _uiState.value.copy(isLoading = false, currentRoom = room)
                    observeRoom(room.id)
                    connectAudio(room, user)
                    onJoined(room.id)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
            )
        }
    }

    fun loadRoomById(roomId: String) {
        val user = currentUser.value ?: return
        observeRoom(roomId)
        val room = _uiState.value.currentRoom
        if (room != null && !_uiState.value.isAudioConnected) {
            connectAudio(room, user)
        }
    }

    private fun observeRoom(roomId: String) {
        roomSubscriptionJob?.cancel()
        val roomFlow = roomRepository.getRoomFlow(roomId) ?: return
        roomSubscriptionJob = viewModelScope.launch {
            roomFlow.collect { updatedRoom ->
                _uiState.value = _uiState.value.copy(currentRoom = updatedRoom)
            }
        }
    }

    private fun connectAudio(room: Room, user: User) {
        viewModelScope.launch {
            val token = room.liveKitToken ?: "token_livekit_mock_${System.currentTimeMillis()}"
            audioService.connect(
                serverUrl = room.liveKitServerUrl,
                token = token,
                participantId = user.id
            )
        }
    }

    fun toggleMicrophone() {
        val room = _uiState.value.currentRoom ?: return
        val user = currentUser.value ?: return
        val newMuted = !_uiState.value.isMicMuted

        viewModelScope.launch {
            audioService.setMicrophoneMuted(newMuted)
            roomRepository.toggleMicrophone(room.id, user.id, newMuted)
        }
    }

    fun claimReaderTurn() {
        val room = _uiState.value.currentRoom ?: return
        val user = currentUser.value ?: return
        roomRepository.setReader(room.id, user.id, user.name)
    }

    fun advanceSection(newIndex: Int) {
        val room = _uiState.value.currentRoom ?: return
        roomRepository.advanceSection(room.id, newIndex)
    }

    fun changeDay(day: Int) {
        val room = _uiState.value.currentRoom ?: return
        roomRepository.updateRoomDay(room.id, day)
    }

    fun leaveRoom(onLeft: () -> Unit) {
        val room = _uiState.value.currentRoom
        val user = currentUser.value
        if (room != null && user != null) {
            roomRepository.leaveRoom(room.id, user.id)
        }
        audioService.disconnect()
        roomSubscriptionJob?.cancel()
        _uiState.value = RoomUiState()
        onLeft()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
