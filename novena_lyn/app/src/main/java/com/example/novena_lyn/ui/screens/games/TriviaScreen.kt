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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
fun TriviaScreen(
    gamesViewModel: GamesViewModel,
    onBack: () -> Unit
) {
    val uiState by gamesViewModel.uiState.collectAsState()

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
                        text = "Trivia Navideña",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavidadRojoOscuro
                    )
                    Text(
                        text = "Puntos: ${uiState.triviaScore} pts",
                        fontSize = 13.sp,
                        color = PinoVerde,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = { gamesViewModel.restartTrivia() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reiniciar Trivia",
                        tint = PinoVerde
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.isTriviaFinished) {
                // Pantalla de Resultados
                FestiveCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🏆", fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "¡Trivia Completada!",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavidadRojoOscuro
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Obtuviste ${uiState.triviaScore} puntos navideños para tu mesa y tu pesebre.",
                            fontSize = 15.sp,
                            color = TextoSecundario,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        FestiveButton(
                            text = "Jugar de Nuevo",
                            onClick = { gamesViewModel.restartTrivia() },
                            style = FestiveButtonStyle.DORADO
                        )
                    }
                }
            } else {
                // Pregunta actual
                val currentQuestion = uiState.triviaQuestions[uiState.currentTriviaIndex]

                FestiveCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pregunta ${uiState.currentTriviaIndex + 1} de ${uiState.triviaQuestions.size}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = OroFestivo
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentQuestion.question,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro,
                        lineHeight = 25.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Opciones de respuesta
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentQuestion.options.forEachIndexed { index, option ->
                            val isSelected = (uiState.selectedOptionIndex == index)
                            val isSubmitted = uiState.isTriviaAnswerSubmitted
                            val isCorrect = (index == currentQuestion.correctIndex)

                            val backgroundColor = when {
                                isSubmitted && isCorrect -> PinoVerde.copy(alpha = 0.2f)
                                isSubmitted && isSelected && !isCorrect -> NavidadRojo.copy(alpha = 0.2f)
                                isSelected -> OroFestivo.copy(alpha = 0.25f)
                                else -> Color(0xFFF7F3EA)
                            }

                            val borderColor = when {
                                isSubmitted && isCorrect -> PinoVerde
                                isSubmitted && isSelected && !isCorrect -> NavidadRojo
                                isSelected -> OroFestivo
                                else -> Color(0xFFE2D8C9)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(backgroundColor)
                                    .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                                    .clickable { gamesViewModel.selectTriviaOption(index) }
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = TextoOscuro
                                    )

                                    if (isSubmitted) {
                                        if (isCorrect) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = PinoVerde)
                                        } else if (isSelected) {
                                            Icon(Icons.Default.Close, contentDescription = null, tint = NavidadRojo)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Dato curioso tras responder
                    if (uiState.isTriviaAnswerSubmitted) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF9E6))
                                .border(1.dp, OroFestivo.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "💡 Dato curioso: ${currentQuestion.funFact}",
                                fontSize = 13.sp,
                                color = TextoOscuro,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!uiState.isTriviaAnswerSubmitted) {
                    FestiveButton(
                        text = "Confirmar Respuesta",
                        onClick = { gamesViewModel.submitTriviaAnswer() },
                        style = FestiveButtonStyle.ROJO,
                        enabled = uiState.selectedOptionIndex != null
                    )
                } else {
                    FestiveButton(
                        text = if (uiState.currentTriviaIndex < uiState.triviaQuestions.size - 1) "Siguiente Pregunta" else "Ver Resultados",
                        onClick = { gamesViewModel.nextTriviaQuestion() },
                        style = FestiveButtonStyle.VERDE
                    )
                }
            }
        }
    }
}
