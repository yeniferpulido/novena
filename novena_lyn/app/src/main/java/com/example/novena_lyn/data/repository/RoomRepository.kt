package com.example.novena_lyn.data.repository

import com.example.novena_lyn.data.model.Participant
import com.example.novena_lyn.data.model.Room
import com.example.novena_lyn.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class RoomRepository {
    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    // Almacenamiento local reactivo para salas activas
    private val activeRooms = mutableMapOf<String, MutableStateFlow<Room?>>()

    // Código de sala -> ID de sala
    private val codeToRoomId = mutableMapOf<String, String>()

    init {
        // Sala demo predeterminada para que el usuario pueda explorar inmediatamente
        val demoCode = "NOV-2026"
        val demoId = "room_demo_colombia"
        val demoRoom = Room(
            id = demoId,
            code = demoCode,
            name = "Novena de los Abuelos",
            hostId = "host_abuela",
            hostName = "Doña Rosalba",
            currentDay = 1,
            currentSectionIndex = 0,
            currentReaderId = "host_abuela",
            currentReaderName = "Doña Rosalba",
            isNovenaActive = true,
            participants = listOf(
                Participant("host_abuela", "Doña Rosalba (Anfitriona)", "pesebre_estrella", isHost = true, isMuted = false, isSpeaking = true, isCurrentReader = true),
                Participant("part_2", "Tío Carlos", "gorro_santa", isHost = false, isMuted = false, isSpeaking = false),
                Participant("part_3", "Prima Valentina", "maracas", isHost = false, isMuted = true, isSpeaking = false),
                Participant("part_4", "Andrés (Medellín)", "reno", isHost = false, isMuted = false, isSpeaking = false)
            )
        )
        activeRooms[demoId] = MutableStateFlow(demoRoom)
        codeToRoomId[demoCode] = demoId
    }

    fun generateUniqueCode(): String {
        val number = Random.nextInt(1000, 9999)
        return "NOV-$number"
    }

    suspend fun createRoom(name: String, hostUser: User, day: Int): Result<Room> {
        val code = generateUniqueCode()
        val roomId = "room_${System.currentTimeMillis()}"

        val hostParticipant = Participant(
            id = hostUser.id,
            name = "${hostUser.name} (Anfitrión)",
            avatarId = hostUser.avatarId,
            isHost = true,
            isMuted = false,
            isSpeaking = false,
            isCurrentReader = true
        )

        val room = Room(
            id = roomId,
            code = code,
            name = name.ifBlank { "Novena Familiar" },
            hostId = hostUser.id,
            hostName = hostUser.name,
            currentDay = day,
            currentSectionIndex = 0,
            currentReaderId = hostUser.id,
            currentReaderName = hostUser.name,
            isNovenaActive = true,
            participants = listOf(hostParticipant),
            liveKitToken = "token_livekit_mock_${System.currentTimeMillis()}"
        )

        activeRooms[roomId] = MutableStateFlow(room)
        codeToRoomId[code] = roomId

        // Si Firestore está disponible, guardamos remotamente
        try {
            firestore?.collection("rooms")?.document(roomId)?.set(room)
        } catch (_: Exception) {}

        return Result.success(room)
    }

    suspend fun joinRoomByCode(code: String, user: User): Result<Room> {
        val normalizedCode = code.trim().uppercase()
        val roomId = codeToRoomId[normalizedCode]

        if (roomId == null) {
            return Result.failure(Exception("No encontramos ninguna sala con el código $normalizedCode. Verifica e intenta de nuevo."))
        }

        val roomFlow = activeRooms[roomId] ?: return Result.failure(Exception("La sala ya no se encuentra activa."))
        val currentRoom = roomFlow.value ?: return Result.failure(Exception("Sala no encontrada."))

        // Evitar duplicar participante
        val existing = currentRoom.participants.find { it.id == user.id }
        val updatedParticipants = if (existing == null) {
            currentRoom.participants + Participant(
                id = user.id,
                name = user.name,
                avatarId = user.avatarId,
                isHost = false,
                isMuted = false,
                isSpeaking = false
            )
        } else {
            currentRoom.participants
        }

        val updatedRoom = currentRoom.copy(participants = updatedParticipants)
        roomFlow.value = updatedRoom

        try {
            firestore?.collection("rooms")?.document(roomId)?.set(updatedRoom)
        } catch (_: Exception) {}

        return Result.success(updatedRoom)
    }

    fun getRoomFlow(roomId: String): StateFlow<Room?>? {
        return activeRooms[roomId]?.asStateFlow()
    }

    fun leaveRoom(roomId: String, userId: String) {
        val flow = activeRooms[roomId] ?: return
        val current = flow.value ?: return
        val filtered = current.participants.filterNot { it.id == userId }
        flow.value = current.copy(participants = filtered)
    }

    fun toggleMicrophone(roomId: String, userId: String, isMuted: Boolean) {
        val flow = activeRooms[roomId] ?: return
        val current = flow.value ?: return
        val updated = current.participants.map {
            if (it.id == userId) it.copy(isMuted = isMuted, isSpeaking = if (isMuted) false else it.isSpeaking) else it
        }
        flow.value = current.copy(participants = updated)
    }

    fun updateParticipantSpeaking(roomId: String, userId: String, isSpeaking: Boolean) {
        val flow = activeRooms[roomId] ?: return
        val current = flow.value ?: return
        val updated = current.participants.map {
            if (it.id == userId) it.copy(isSpeaking = isSpeaking) else it
        }
        flow.value = current.copy(participants = updated)
    }

    fun advanceSection(roomId: String, nextSectionIndex: Int) {
        val flow = activeRooms[roomId] ?: return
        val current = flow.value ?: return
        flow.value = current.copy(currentSectionIndex = nextSectionIndex)
    }

    fun setReader(roomId: String, readerId: String, readerName: String) {
        val flow = activeRooms[roomId] ?: return
        val current = flow.value ?: return
        val updatedParticipants = current.participants.map {
            it.copy(isCurrentReader = (it.id == readerId))
        }
        flow.value = current.copy(
            currentReaderId = readerId,
            currentReaderName = readerName,
            participants = updatedParticipants
        )
    }

    fun updateRoomDay(roomId: String, day: Int) {
        val flow = activeRooms[roomId] ?: return
        val current = flow.value ?: return
        flow.value = current.copy(currentDay = day, currentSectionIndex = 0)
    }
}
