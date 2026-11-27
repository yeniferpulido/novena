package com.example.novena_lyn.ui.screens.room

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import com.example.novena_lyn.ui.components.FestiveBackground
import com.example.novena_lyn.ui.components.FestiveButton
import com.example.novena_lyn.ui.components.FestiveButtonStyle
import com.example.novena_lyn.ui.components.FestiveCard
import com.example.novena_lyn.ui.theme.BlancoPuro
import com.example.novena_lyn.ui.theme.CremaNavidad
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario
import com.example.novena_lyn.ui.viewmodel.RoomViewModel

@Composable
fun JoinRoomScreen(
    roomViewModel: RoomViewModel,
    onRoomJoined: (String) -> Unit,
    onBack: () -> Unit
) {
    var roomCode by remember { mutableStateOf("") }
    val uiState by roomViewModel.uiState.collectAsState()

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Barra superior
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = NavidadRojo
                    )
                }
                Text(
                    text = "Unirse a una Sala",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavidadRojoOscuro
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            FestiveCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ingresa el Código de Invitación",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )

                Text(
                    text = "Escribe el código de 4 a 8 caracteres que te compartió el anfitrión (ej. NOV-2026).",
                    fontSize = 13.sp,
                    color = TextoSecundario,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                OutlinedTextField(
                    value = roomCode,
                    onValueChange = { roomCode = it.uppercase() },
                    label = { Text("Código de la Sala (ej. NOV-2026)") },
                    leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null, tint = OroFestivo) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CremaNavidad,
                        unfocusedContainerColor = BlancoPuro,
                        focusedIndicatorColor = OroFestivo
                    )
                )

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = uiState.errorMessage!!,
                        color = NavidadRojo,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PinoVerde)
                    }
                } else {
                    FestiveButton(
                        text = "Unirse a la Sala",
                        onClick = {
                            if (roomCode.isNotBlank()) {
                                roomViewModel.joinRoom(roomCode, onRoomJoined)
                            }
                        },
                        style = FestiveButtonStyle.VERDE,
                        enabled = roomCode.isNotBlank()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sugerencia rápida: Sala Demo
            FestiveCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    roomCode = "NOV-2026"
                    roomViewModel.joinRoom("NOV-2026", onRoomJoined)
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(OroFestivo.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = PinoVerde)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Sala Demo: Novena de los Abuelos",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )
                        Text(
                            text = "Código rápido: NOV-2026 • 4 conectados",
                            fontSize = 12.sp,
                            color = PinoVerde,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
