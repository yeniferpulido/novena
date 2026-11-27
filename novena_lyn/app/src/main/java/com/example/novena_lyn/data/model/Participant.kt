package com.example.novena_lyn.data.model

data class Participant(
    val id: String = "",
    val name: String = "",
    val avatarId: String = "gorro_santa",
    val isHost: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val isCurrentReader: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis()
)
