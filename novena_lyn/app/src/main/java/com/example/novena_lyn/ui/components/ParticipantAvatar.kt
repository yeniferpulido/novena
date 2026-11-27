package com.example.novena_lyn.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.data.model.Participant
import com.example.novena_lyn.data.model.User
import com.example.novena_lyn.ui.theme.BlancoPuro
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.TextoOscuro

@Composable
fun ParticipantAvatar(
    participant: Participant,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 68.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (participant.isSpeaking) 1.15f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaking_pulse"
    )

    val avatarEmoji = User.AVATARS.find { it.id == participant.avatarId }?.emoji ?: "🎅"

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Halo de voz (cuando habla)
            if (participant.isSpeaking) {
                Box(
                    modifier = Modifier
                        .size(avatarSize + 12.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(OroFestivo.copy(alpha = 0.35f))
                )
            }

            // Círculo principal del avatar
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(if (participant.isHost) PinoVerde.copy(alpha = 0.15f) else Color(0xFFF6F0E6))
                    .border(
                        width = if (participant.isSpeaking) 3.dp else 2.dp,
                        color = when {
                            participant.isSpeaking -> OroFestivo
                            participant.isHost -> PinoVerde
                            else -> Color(0xFFDFD7CC)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarEmoji,
                    fontSize = (avatarSize.value * 0.45f).sp
                )
            }

            // Indicador de micrófono silenciado
            if (participant.isMuted) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 2.dp, y = 2.dp)
                        .clip(CircleShape)
                        .background(NavidadRojo)
                        .border(1.5.dp, BlancoPuro, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MicOff,
                        contentDescription = "Silenciado",
                        tint = BlancoPuro,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Distintivo de Lector Activo
            if (participant.isCurrentReader) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(OroFestivo)
                        .border(1.dp, BlancoPuro, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📖",
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = participant.name,
            fontSize = 12.sp,
            fontWeight = if (participant.isCurrentReader) FontWeight.Bold else FontWeight.Medium,
            color = if (participant.isCurrentReader) NavidadRojo else TextoOscuro,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (participant.isHost) {
            Text(
                text = "Anfitrión",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PinoVerde
            )
        }
    }
}
