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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.data.model.GameType
import com.example.novena_lyn.ui.components.FestiveBackground
import com.example.novena_lyn.ui.components.FestiveCard
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario

@Composable
fun GamesScreen(
    onNavigateToBingo: () -> Unit,
    onNavigateToTrivia: () -> Unit,
    onNavigateToAguinaldos: (String) -> Unit,
    onBack: () -> Unit
) {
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
                    text = "Juegos de Aguinaldos",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavidadRojoOscuro
                )
            }

            Text(
                text = "Diviértete con las tradiciones más alegres de Colombia. Gana puntos para tu mesa navideña.",
                fontSize = 13.sp,
                color = TextoSecundario,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
            )

            // Lista de juegos
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GameCardItem(
                    type = GameType.BINGO_NAVIDENO,
                    accentColor = NavidadRojo,
                    onClick = onNavigateToBingo
                )

                GameCardItem(
                    type = GameType.TRIVIA_COLOMBIANA,
                    accentColor = PinoVerde,
                    onClick = onNavigateToTrivia
                )

                GameCardItem(
                    type = GameType.TRES_PIES,
                    accentColor = Color(0xFFDE7C2A),
                    onClick = { onNavigateToAguinaldos("Tres Pies") }
                )

                GameCardItem(
                    type = GameType.PAJITA_EN_BOCA,
                    accentColor = Color(0xFF6B1135),
                    onClick = { onNavigateToAguinaldos("Pajita en Boca") }
                )

                GameCardItem(
                    type = GameType.DAR_Y_NO_RECIBIR,
                    accentColor = Color(0xFF0F3E23),
                    onClick = { onNavigateToAguinaldos("Dar y No Recibir") }
                )
            }
        }
    }
}

@Composable
fun GameCardItem(
    type: GameType,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    FestiveCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = type.icon, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = type.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = type.description,
                    fontSize = 12.sp,
                    color = TextoSecundario,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Jugar",
                tint = accentColor
            )
        }
    }
}
