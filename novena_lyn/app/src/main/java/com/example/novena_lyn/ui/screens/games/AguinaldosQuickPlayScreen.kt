package com.example.novena_lyn.ui.screens.games

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.ui.components.FestiveBackground
import com.example.novena_lyn.ui.components.FestiveButton
import com.example.novena_lyn.ui.components.FestiveButtonStyle
import com.example.novena_lyn.ui.components.FestiveCard
import com.example.novena_lyn.ui.theme.BlancoPuro
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario
import com.example.novena_lyn.ui.viewmodel.GamesViewModel

@Composable
fun AguinaldosQuickPlayScreen(
    gameTitle: String,
    gamesViewModel: GamesViewModel,
    onBack: () -> Unit
) {
    val uiState by gamesViewModel.uiState.collectAsState()

    val (icon, instructions) = when (gameTitle) {
        "Tres Pies" -> "🦶" to "Consiste en pasar disimuladamente un pie entre los pies de tu contrincante mientras está distraído y gritar: ¡Tres pies, mis aguinaldos! Gana quien más veces sorprenda al otro."
        "Pajita en Boca" -> "🌾" to "Cada jugador debe tener una pajita, palillo o dulce navideño en la boca. Cada vez que alguien te hable debes responder con la pajita en la boca. Si respondes sin ella y el otro dice: ¡Pajita en boca!, pierdes el punto."
        "Dar y No Recibir" -> "🎁" to "¡La trampa navideña clásica! No debes recibir NADA que te entreguen directamente con la mano. Si tu amigo te dice 'ten esto un segundo' y lo tomas, te gritarán: ¡Mis aguinaldos!"
        else -> "🎲" to "Juego tradicional de aguinaldos colombianos para jugar con tus seres queridos."
    }

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Cabecera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = NavidadRojo
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Juego: $gameTitle",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavidadRojoOscuro
                    )
                    Text(
                        text = "Árbitro y Marcador en Vivo",
                        fontSize = 12.sp,
                        color = PinoVerde
                    )
                }

                IconButton(onClick = { gamesViewModel.resetAguinaldoScores() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reiniciar Marcador",
                        tint = PinoVerde
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tarjeta de Reglas
            FestiveCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = icon, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "¿Cómo se juega?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = instructions,
                    fontSize = 14.sp,
                    color = TextoSecundario,
                    lineHeight = 21.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Marcador en Vivo entre 2 Jugadores
            FestiveCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = BlancoPuro
            ) {
                Text(
                    text = "Marcador de Aguinaldos",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Jugador 1 (Tú)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Tú (Jugador 1)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PinoVerde)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "${uiState.scorePlayer1}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = PinoVerde)
                        Spacer(modifier = Modifier.height(8.dp))
                        IconButton(
                            onClick = { gamesViewModel.addPointAguinaldo(1, gameTitle) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(PinoVerde)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Punto", tint = BlancoPuro)
                        }
                    }

                    Text(text = "VS", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = OroFestivo)

                    // Jugador 2 (Contrincante)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Contrincante", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavidadRojo)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "${uiState.scorePlayer2}", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = NavidadRojo)
                        Spacer(modifier = Modifier.height(8.dp))
                        IconButton(
                            onClick = { gamesViewModel.addPointAguinaldo(2, gameTitle) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NavidadRojo)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Punto", tint = BlancoPuro)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Log de última jugada
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF6F0E4))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.lastAguinaldoAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoOscuro
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            FestiveButton(
                text = "¡Grité Mis Aguinaldos! (+10 pts)",
                onClick = { gamesViewModel.addPointAguinaldo(1, gameTitle) },
                style = FestiveButtonStyle.DORADO
            )
        }
    }
}
