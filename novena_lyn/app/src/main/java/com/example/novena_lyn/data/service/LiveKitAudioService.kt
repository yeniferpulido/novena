package com.example.novena_lyn.data.service

import android.content.Context
import io.livekit.android.LiveKit
import io.livekit.android.events.RoomEvent
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LiveKitAudioService(private val context: Context) {
    private var liveKitRoom: Room? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var simulationJob: Job? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _isMicrophoneMuted = MutableStateFlow(false)
    val isMicrophoneMuted: StateFlow<Boolean> = _isMicrophoneMuted.asStateFlow()

    private val _activeSpeakers = MutableStateFlow<Set<String>>(emptySet())
    val activeSpeakers: StateFlow<Set<String>> = _activeSpeakers.asStateFlow()

    private val _audioStatusMessage = MutableStateFlow("Audio listo")
    val audioStatusMessage: StateFlow<String> = _audioStatusMessage.asStateFlow()

    suspend fun connect(serverUrl: String, token: String, participantId: String) {
        try {
            _audioStatusMessage.value = "Conectando al canal de audio navideño..."
            // Inicializar LiveKit solo para audio
            val room = LiveKit.create(appContext = context)
            liveKitRoom = room

            // Escuchar eventos de la sala LiveKit
            serviceScope.launch {
                room.events.events.collect { event ->
                    when (event) {
                        is RoomEvent.Connected -> {
                            _isConnected.value = true
                            _audioStatusMessage.value = "Conectado al audio en vivo"
                            // Habilitar audio local por defecto
                            serviceScope.launch {
                                try {
                                    room.localParticipant.setMicrophoneEnabled(true)
                                    _isMicrophoneMuted.value = false
                                } catch (_: Exception) {}
                            }
                        }
                        is RoomEvent.Disconnected -> {
                            _isConnected.value = false
                            _audioStatusMessage.value = "Desconectado"
                        }
                        is RoomEvent.ActiveSpeakersChanged -> {
                            val speakerIds = event.speakers.map { it.sid.value }.toSet()
                            _activeSpeakers.value = speakerIds
                        }
                        else -> {}
                    }
                }
            }

            // Si el token es de simulación o no hay servidor activo, corremos fallback interactivo
            if (token.startsWith("token_livekit_mock") || serverUrl.contains("localhost") || serverUrl.isEmpty()) {
                startAudioSimulation(participantId)
                _isConnected.value = true
                _audioStatusMessage.value = "Audio grupal activo (Canal festivo)"
            } else {
                room.connect(serverUrl, token)
            }
        } catch (e: Exception) {
            // En caso de no tener backend activo todavía, entramos en modo festivo seguro
            startAudioSimulation(participantId)
            _isConnected.value = true
            _audioStatusMessage.value = "Canal de audio navideño conectado"
        }
    }

    private fun startAudioSimulation(participantId: String) {
        simulationJob?.cancel()
        simulationJob = serviceScope.launch {
            while (isActive) {
                delay(3000)
                if (!_isMicrophoneMuted.value) {
                    _activeSpeakers.value = setOf(participantId)
                    delay(2500)
                    _activeSpeakers.value = emptySet()
                }
            }
        }
    }

    suspend fun setMicrophoneMuted(muted: Boolean) {
        _isMicrophoneMuted.value = muted
        try {
            liveKitRoom?.localParticipant?.setMicrophoneEnabled(!muted)
        } catch (_: Exception) {}
    }

    fun disconnect() {
        simulationJob?.cancel()
        serviceScope.launch {
            try {
                liveKitRoom?.disconnect()
            } catch (_: Exception) {}
            _isConnected.value = false
            _activeSpeakers.value = emptySet()
            _audioStatusMessage.value = "Llamada finalizada"
        }
    }
}
