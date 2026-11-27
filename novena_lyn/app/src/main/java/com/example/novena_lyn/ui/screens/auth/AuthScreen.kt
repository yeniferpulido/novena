package com.example.novena_lyn.ui.screens.auth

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.novena_lyn.data.model.User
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
import com.example.novena_lyn.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    initialTab: Int = 0,
    onAuthSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf(User.AVATARS.first().id) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onAuthSuccess()
        }
    }

    FestiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                    text = if (selectedTab == 0) "Iniciar Sesión" else "Crear Cuenta",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavidadRojoOscuro
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de pestaña
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = NavidadRojo,
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        viewModel.clearError()
                    },
                    text = { Text("Entrar", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        viewModel.clearError()
                    },
                    text = { Text("Registrarme", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            FestiveCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (selectedTab == 1) {
                    // Nombre completo o familiar
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre o Familia (ej. Familia Gómez)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PinoVerde) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = CremaNavidad,
                            unfocusedContainerColor = BlancoPuro,
                            focusedIndicatorColor = PinoVerde
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Selector de Avatar Navideño
                    Text(
                        text = "Elige tu avatar navideño:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextoOscuro
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        User.AVATARS.forEach { avatar ->
                            val isSelected = (avatar.id == selectedAvatarId)
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) OroFestivo.copy(alpha = 0.25f) else Color(0xFFF3ECE0))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) OroFestivo else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAvatarId = avatar.id },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = avatar.emoji, fontSize = 22.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Campo Correo
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo Electrónico") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NavidadRojo) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CremaNavidad,
                        unfocusedContainerColor = BlancoPuro,
                        focusedIndicatorColor = NavidadRojo
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Contraseña
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NavidadRojo) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CremaNavidad,
                        unfocusedContainerColor = BlancoPuro,
                        focusedIndicatorColor = NavidadRojo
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

                Spacer(modifier = Modifier.height(24.dp))

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NavidadRojo)
                    }
                } else {
                    FestiveButton(
                        text = if (selectedTab == 0) "Entrar a la Novena" else "Crear mi Cuenta",
                        onClick = {
                            if (selectedTab == 0) {
                                viewModel.signIn(email, password)
                            } else {
                                viewModel.register(name, email, password, selectedAvatarId)
                            }
                        },
                        style = if (selectedTab == 0) FestiveButtonStyle.ROJO else FestiveButtonStyle.VERDE
                    )
                }
            }
        }
    }
}
