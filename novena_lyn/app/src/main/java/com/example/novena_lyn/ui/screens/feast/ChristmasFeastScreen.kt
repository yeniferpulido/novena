package com.example.novena_lyn.ui.screens.feast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Restaurant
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
import com.example.novena_lyn.ui.viewmodel.CornerViewModel

@Composable
fun ChristmasFeastScreen(
    cornerViewModel: CornerViewModel,
    onBack: () -> Unit
) {
    val user by cornerViewModel.currentUser.collectAsState()
    val feastItems by cornerViewModel.feastItems.collectAsState()
    val uiState by cornerViewModel.uiState.collectAsState()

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
                        text = "Compartir Navideño",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavidadRojoOscuro
                    )
                    Text(
                        text = "Mesa Comunitaria Tradicional",
                        fontSize = 12.sp,
                        color = PinoVerde
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(OroFestivo)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "⭐ ${user?.points ?: 0} pts",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E1F00)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mesa navideña virtual ilustrada
            FestiveCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFFFFF7EA)
            ) {
                Text(
                    text = "Mesa Navideña Compartida",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )

                Text(
                    text = "Platos típicos servidos por ti y tus seres queridos para esta novena.",
                    fontSize = 12.sp,
                    color = TextoSecundario,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                // Visualización de la Mesa con la comida servida
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF8B4513).copy(alpha = 0.12f))
                        .border(1.5.dp, Color(0xFF8B4513).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        feastItems.forEach { item ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(BlancoPuro)
                                        .border(1.dp, OroFestivo, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = item.emoji, fontSize = 24.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "x${item.quantityShared}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavidadRojoOscuro
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.feedbackMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PinoVerde.copy(alpha = 0.15f))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.feedbackMessage!!,
                        color = PinoVerde,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Servir platos a la mesa (Canjea tus puntos):",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                feastItems.forEach { item ->
                    FestiveCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = BlancoPuro
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFBF4E8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = item.emoji, fontSize = 26.sp)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = item.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoOscuro
                                    )
                                    Text(
                                        text = item.description,
                                        fontSize = 11.sp,
                                        color = TextoSecundario,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Costo: ${item.pointsCost} puntos",
                                        fontSize = 12.sp,
                                        color = OroFestivo,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            FestiveButton(
                                text = "Servir",
                                onClick = { cornerViewModel.shareFood(item) },
                                style = FestiveButtonStyle.DORADO,
                                modifier = Modifier.width(96.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
