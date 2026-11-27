package com.example.novena_lyn.ui.screens.room

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.ui.components.FestiveBackground
import com.example.novena_lyn.ui.components.FestiveButton
import com.example.novena_lyn.ui.components.FestiveButtonStyle
import com.example.novena_lyn.ui.components.FestiveCard
import com.example.novena_lyn.ui.components.FestiveOutlinedButton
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
fun CreateRoomScreen(
    roomViewModel: RoomViewModel,
    onRoomCreated: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by roomViewModel.currentUser.collectAsState()
    val uiState by roomViewModel.uiState.collectAsState()

    var roomName by remember { mutableStateOf("Novena en Familia") }
    var selectedDay by remember { mutableIntStateOf(1) }
    val previewCode = remember { "NOV-${(1000..9999).random()}" }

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
                    text = "Crear Sala de Novena",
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
                    text = "Configuración de la Sala",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Nombre de la sala
                OutlinedTextField(
                    value = roomName,
                    onValueChange = { roomName = it },
                    label = { Text("Nombre de la Sala") },
                    leadingIcon = { Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = NavidadRojo) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CremaNavidad,
                        unfocusedContainerColor = BlancoPuro,
                        focusedIndicatorColor = NavidadRojo
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Nombre del anfitrión (informativo)
                OutlinedTextField(
                    value = currentUser?.name ?: "Anfitrión",
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Anfitrión de la Sala") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PinoVerde) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        disabledContainerColor = Color(0xFFF7F3EA),
                        disabledTextColor = TextoOscuro
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Selector de Día de la Novena
                Text(
                    text = "Día para iniciar (1 al 9):",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextoOscuro
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..9).forEach { day ->
                        val isSelected = (day == selectedDay)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) NavidadRojo else Color(0xFFF0E8DC))
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) OroFestivo else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedDay = day },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$day",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) BlancoPuro else TextoOscuro
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Código generado previsto
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OroFestivo.copy(alpha = 0.2f))
                        .border(1.5.dp, OroFestivo, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Código de Invitación previsto",
                            fontSize = 12.sp,
                            color = TextoSecundario
                        )
                        Text(
                            text = previewCode,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavidadRojoOscuro,
                            letterSpacing = 2.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Compartir código por WhatsApp u otras apps
                FestiveOutlinedButton(
                    text = "Compartir Invitación con Amigos",
                    icon = { Icon(Icons.Default.Share, contentDescription = null, tint = PinoVerde) },
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "¡Hola! Te invito a rezar la Novena de Aguinaldos en Novena Fest. Únete a mi sala '$roomName' usando el código: $previewCode 🎄⭐"
                            )
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Invitar a la Novena")
                        context.startActivity(shareIntent)
                    },
                    color = PinoVerde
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

                Spacer(modifier = Modifier.height(22.dp))

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NavidadRojo)
                    }
                } else {
                    FestiveButton(
                        text = "Crear Sala e Iniciar Audio",
                        onClick = {
                            roomViewModel.createRoom(
                                name = roomName,
                                day = selectedDay,
                                onCreated = onRoomCreated
                            )
                        },
                        style = FestiveButtonStyle.ROJO
                    )
                }
            }
        }
    }
}
