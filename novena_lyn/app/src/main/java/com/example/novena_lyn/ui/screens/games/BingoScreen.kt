package com.example.novena_lyn.ui.screens.games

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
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
fun BingoScreen(
    gamesViewModel: GamesViewModel,
    onBack: () -> Unit
) {
    val uiState by gamesViewModel.uiState.collectAsState()

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                        text = "Bingo Navideño",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavidadRojoOscuro
                    )
                    Text(
                        text = "Marca las figuras cantadas",
                        fontSize = 12.sp,
                        color = PinoVerde
                    )
                }

                IconButton(onClick = { gamesViewModel.resetBingo() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Nuevo Cartón",
                        tint = PinoVerde
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Balotera: última figura cantada
            FestiveCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = BlancoPuro
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Balotera de Aguinaldos",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextoSecundario
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = uiState.lastCalledFigure?.let { "¡Salió: $it!" } ?: "¡Presiona para cantar la primera figura!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (uiState.lastCalledFigure != null) NavidadRojoOscuro else TextoSecundario,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Cantadas: ${uiState.calledFigures.size} de 16 figuras",
                        fontSize = 11.sp,
                        color = PinoVerde,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Banner de Victoria
            if (uiState.isBingoWon) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OroFestivo)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🎉 ¡BIIINGO NAVIDEÑO! Ganaste 100 puntos ⭐",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2C1F00)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Cartón de Bingo (3x3)
            FestiveCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(
                    text = "Tu Cartón Navideño:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.bingoCard) { figure ->
                        val isMarked = uiState.markedFigures.contains(figure)
                        val isCalled = uiState.calledFigures.contains(figure)

                        Box(
                            modifier = Modifier
                                .height(80.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isMarked -> PinoVerde
                                        isCalled -> OroFestivo.copy(alpha = 0.25f)
                                        else -> Color(0xFFF6F0E6)
                                    }
                                )
                                .border(
                                    width = if (isMarked) 2.dp else 1.dp,
                                    color = if (isMarked) OroFestivo else Color(0xFFDFD5C6),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { gamesViewModel.toggleBingoMark(figure) }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (isMarked) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Marcado",
                                        tint = BlancoPuro,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = figure,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMarked) BlancoPuro else TextoOscuro,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Botón Cantar Balota
            FestiveButton(
                text = "Cantar Siguiente Balota",
                onClick = { gamesViewModel.callNextBingoFigure() },
                style = FestiveButtonStyle.ROJO,
                icon = { Icon(Icons.Default.Casino, contentDescription = null, tint = BlancoPuro) }
            )
        }
    }
}
