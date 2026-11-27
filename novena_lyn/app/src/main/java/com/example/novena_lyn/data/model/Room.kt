package com.example.novena_lyn.data.model

data class Room(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val currentDay: Int = 1,
    val currentSectionIndex: Int = 0,
    val currentReaderId: String = "",
    val currentReaderName: String = "",
    val isNovenaActive: Boolean = false,
    val participants: List<Participant> = emptyList(),
    val liveKitToken: String? = null,
    val liveKitServerUrl: String = "wss://novenafest.livekit.cloud",
    val createdAt: Long = System.currentTimeMillis()
)
