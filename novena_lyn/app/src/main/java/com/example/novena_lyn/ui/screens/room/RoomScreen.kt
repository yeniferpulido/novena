package com.example.novena_lyn.ui.screens.room

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.ui.components.AudioControlBar
import com.example.novena_lyn.ui.components.FestiveBackground
import com.example.novena_lyn.ui.components.FestiveButton
import com.example.novena_lyn.ui.components.FestiveButtonStyle
import com.example.novena_lyn.ui.components.FestiveCard
import com.example.novena_lyn.ui.components.ParticipantAvatar
import com.example.novena_lyn.ui.theme.BlancoPuro
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario
import com.example.novena_lyn.ui.viewmodel.RoomViewModel

@Composable
fun RoomScreen(
    roomId: String,
    roomViewModel: RoomViewModel,
    onOpenNovena: (Int, String) -> Unit,
    onLeaveRoom: () -> Unit
) {
    val uiState by roomViewModel.uiState.collectAsState()
    val currentUser by roomViewModel.currentUser.collectAsState()
    val activeSpeakers by roomViewModel.activeSpeakers.collectAsState()

    var lastReaction by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(roomId) {
        roomViewModel.loadRoomById(roomId)
    }

    val room = uiState.currentRoom

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Cabecera de la Sala
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { roomViewModel.leaveRoom(onLeaveRoom) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Salir",
                            tint = NavidadRojo
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = room?.name ?: "Sala Navideña",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavidadRojoOscuro
                        )
                        Text(
                            text = "Código: ${room?.code ?: "---"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PinoVerde
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(OroFestivo.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Día ${room?.currentDay ?: 1}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavidadRojoOscuro
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Banner de Audio Exclusivo (Sin video, privacidad y tradición)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(PinoVerde.copy(alpha = 0.12f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🎙️ Audio Grupal en Vivo • Hablando en familia",
                        fontSize = 12.sp,
                        color = PinoVerde,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rejilla de Participantes Conectados
            FestiveCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Participantes (${room?.participants?.size ?: 0})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )

                    if (lastReaction != null) {
                        Text(
                            text = "Reacción: $lastReaction",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavidadRojo
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val participants = room?.participants ?: emptyList()
                val updatedParticipants = participants.map { p ->
                    // Si el audio service detecta este speaker
                    if (activeSpeakers.contains(p.id)) p.copy(isSpeaking = true) else p
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(updatedParticipants) { participant ->
                        ParticipantAvatar(
                            participant = participant,
                            avatarSize = 64.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón para Ir a la Novena Sincronizada
            FestiveButton(
                text = "Abrir Novena del Día ${room?.currentDay ?: 1}",
                onClick = {
                    onOpenNovena(room?.currentDay ?: 1, roomId)
                },
                style = FestiveButtonStyle.DORADO,
                icon = {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color(0xFF2E1F00))
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Barra de Reacciones Rápidas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf(
                    "🔔" to "Campana",
                    "🪇" to "Maracas",
                    "👏" to "Aplausos",
                    "✨" to "¡Amén!",
                    "🎄" to "Árbol"
                ).forEach { (emoji, label) ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(BlancoPuro)
                            .border(1.dp, OroFestivo.copy(alpha = 0.5f), CircleShape)
                            .clickable { lastReaction = "$emoji $label" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Barra de Controles de Audio LiveKit
            val isCurrentReader = room?.currentReaderId == currentUser?.id

            AudioControlBar(
                isMuted = uiState.isMicMuted,
                onToggleMute = { roomViewModel.toggleMicrophone() },
                onLeaveRoom = { roomViewModel.leaveRoom(onLeaveRoom) },
                onClaimReaderTurn = { roomViewModel.claimReaderTurn() },
                isCurrentReader = isCurrentReader,
                statusText = uiState.audioStatus
            )
        }
    }
}
