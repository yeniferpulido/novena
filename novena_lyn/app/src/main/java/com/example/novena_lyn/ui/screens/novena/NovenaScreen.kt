package com.example.novena_lyn.ui.screens.novena

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.novena_lyn.ui.theme.CremaTarjeta
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario
import com.example.novena_lyn.ui.viewmodel.NovenaViewModel

@Composable
fun NovenaScreen(
    day: Int,
    roomId: String?,
    novenaViewModel: NovenaViewModel,
    onBack: () -> Unit
) {
    val uiState by novenaViewModel.uiState.collectAsState()

    LaunchedEffect(day) {
        novenaViewModel.selectDay(day)
    }

    val currentSection = uiState.sections[uiState.currentSectionIndex]
    val progress = (uiState.currentSectionIndex + 1).toFloat() / uiState.sections.size.toFloat()

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Barra superior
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
                        text = "Novena de Aguinaldos",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavidadRojoOscuro
                    )
                    Text(
                        text = "Día ${uiState.currentDay} de 9 (16 al 24 Dic)",
                        fontSize = 13.sp,
                        color = PinoVerde,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Selector rápido de día (1 al 9)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(OroFestivo.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Día ${uiState.currentDay}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavidadRojoOscuro
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Selector horizontal de días
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (1..9).forEach { d ->
                    val isSelected = (d == uiState.currentDay)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) NavidadRojo else Color(0xFFF2ECE0))
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) OroFestivo else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { novenaViewModel.selectDay(d) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$d",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) BlancoPuro else TextoOscuro
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Barra de progreso de lectura
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Paso ${uiState.currentSectionIndex + 1} de ${uiState.sections.size}: ${currentSection.title}",
                        fontSize = 12.sp,
                        color = TextoSecundario,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = NavidadRojo,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = NavidadRojo,
                    trackColor = Color(0xFFEADBCE)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tarjeta de Lectura Principal
            FestiveCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = currentSection.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavidadRojoOscuro
                    )

                    Text(
                        text = currentSection.subtitle,
                        fontSize = 14.sp,
                        color = PinoVerde,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
                    )

                    // Si es la sección de Villancicos, mostrar selector y letras
                    if (currentSection.id == "villancicos") {
                        Text(
                            text = "Selecciona un Villancico:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.villancicos.forEachIndexed { idx, villancico ->
                                val isSelected = (idx == uiState.selectedVillancicoIndex)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) PinoVerde else Color(0xFFF3ECE0))
                                        .clickable { novenaViewModel.selectVillancico(idx) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = villancico.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) BlancoPuro else TextoOscuro
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val activeVillancico = uiState.villancicos[uiState.selectedVillancicoIndex]
                        Text(
                            text = "Ritmo: ${activeVillancico.rhythm}",
                            fontSize = 12.sp,
                            color = OroFestivo,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = activeVillancico.lyrics,
                            fontSize = 15.sp,
                            color = TextoOscuro,
                            lineHeight = 24.sp
                        )
                    } else {
                        // Texto normal de oración o consideración
                        Text(
                            text = currentSection.text,
                            fontSize = 16.sp,
                            color = TextoOscuro,
                            lineHeight = 26.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Acompañamiento festivo (tocar pandereta/maracas)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CremaTarjeta)
                            .border(1.dp, OroFestivo.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Acompaña con el coro:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoOscuro
                                )
                                Text(
                                    text = "Toques festivos: ${uiState.rhythmCount}",
                                    fontSize = 11.sp,
                                    color = PinoVerde
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("🪇", "🔔", "🥁").forEach { instrument ->
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(BlancoPuro)
                                            .border(1.dp, OroFestivo, CircleShape)
                                            .clickable { novenaViewModel.tapRhythmInstrument(instrument) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = instrument, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botones de Navegación entre Secciones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.currentSectionIndex > 0) {
                    Box(modifier = Modifier.weight(1f)) {
                        FestiveButton(
                            text = "Anterior",
                            onClick = { novenaViewModel.previousSection() },
                            style = FestiveButtonStyle.VERDE,
                            icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = BlancoPuro) }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    val isLast = uiState.currentSectionIndex == uiState.sections.size - 1
                    FestiveButton(
                        text = if (isLast) "Finalizar (+50 pts)" else "Siguiente",
                        onClick = { novenaViewModel.nextSection() },
                        style = if (isLast) FestiveButtonStyle.DORADO else FestiveButtonStyle.ROJO,
                        icon = {
                            Icon(
                                if (isLast) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = if (isLast) Color(0xFF2E1F00) else BlancoPuro
                            )
                        }
                    )
                }
            }
        }
    }
}
