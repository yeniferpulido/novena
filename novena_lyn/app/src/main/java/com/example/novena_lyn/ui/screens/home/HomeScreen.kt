package com.example.novena_lyn.ui.screens.home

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.data.model.User
import com.example.novena_lyn.ui.components.FestiveBackground
import com.example.novena_lyn.ui.components.FestiveButton
import com.example.novena_lyn.ui.components.FestiveButtonStyle
import com.example.novena_lyn.ui.components.FestiveCard
import com.example.novena_lyn.ui.theme.BlancoPuro
import com.example.novena_lyn.ui.theme.CremaTarjeta
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.PinoVerdeOscuro
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario
import com.example.novena_lyn.ui.viewmodel.AuthViewModel

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    onCreateRoom: () -> Unit,
    onJoinRoom: () -> Unit,
    onOpenNovena: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenFeast: () -> Unit,
    onOpenCorner: () -> Unit,
    onSignOut: () -> Unit
) {
    val user by authViewModel.currentUser.collectAsState()
    val avatarEmoji = User.AVATARS.find { it.id == user?.avatarId }?.emoji ?: "🎅"

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // Cabecera de bienvenida y perfil
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(OroFestivo.copy(alpha = 0.25f))
                            .border(2.dp, OroFestivo, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = avatarEmoji, fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "¡Feliz Navidad!",
                            fontSize = 13.sp,
                            color = PinoVerde,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = user?.name ?: "Parrandero",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavidadRojoOscuro
                        )
                    }
                }

                // Insignia de Puntos + Salir
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(OroFestivo)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⭐ ${user?.points ?: 0} pts",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C1E00)
                        )
                    }

                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Cerrar Sesión",
                            tint = TextoSecundario
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tarjeta de Salas Virtuales (Crear / Unirse)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NavidadRojo),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🎄", fontSize = 26.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Salas de Novena Virtual",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlancoPuro
                        )
                    }

                    Text(
                        text = "Conéctate por audio en vivo con tu familia y recen la novena juntos sin importar la distancia.",
                        fontSize = 13.sp,
                        color = BlancoPuro.copy(alpha = 0.9f),
                        modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            FestiveButton(
                                text = "Crear Sala",
                                onClick = onCreateRoom,
                                style = FestiveButtonStyle.DORADO,
                                icon = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF2E1F00))
                                }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            FestiveButton(
                                text = "Unirse",
                                onClick = onJoinRoom,
                                style = FestiveButtonStyle.VERDE,
                                icon = {
                                    Icon(Icons.Default.MeetingRoom, contentDescription = null, tint = BlancoPuro)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Título de Actividades
            Text(
                text = "Celebración Navideña",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Grid de 4 opciones principales
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeActionCard(
                    title = "Novena Tradicional",
                    subtitle = "9 días de oraciones y gozos",
                    icon = Icons.Default.MenuBook,
                    emoji = "📖",
                    accentColor = NavidadRojo,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenNovena
                )

                HomeActionCard(
                    title = "Juegos de Aguinaldos",
                    subtitle = "Bingo, trivia y tres pies",
                    icon = Icons.Default.Celebration,
                    emoji = "🎲",
                    accentColor = PinoVerde,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenGames
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeActionCard(
                    title = "Compartir Navideño",
                    subtitle = "Buñuelos y natilla virtual",
                    icon = Icons.Default.Restaurant,
                    emoji = "🍮",
                    accentColor = Color(0xFFDE7C2A),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenFeast
                )

                HomeActionCard(
                    title = "Rincón Navideño",
                    subtitle = "Decora tu árbol y pesebre",
                    icon = Icons.Default.Park,
                    emoji = "🌟",
                    accentColor = PinoVerdeOscuro,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenCorner
                )
            }
        }
    }
}

@Composable
fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    emoji: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FestiveCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = BlancoPuro,
        cornerRadius = 20.dp
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 24.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextoOscuro
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = TextoSecundario,
            lineHeight = 16.sp
        )
    }
}
