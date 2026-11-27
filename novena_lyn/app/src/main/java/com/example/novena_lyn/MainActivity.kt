package com.example.novena_lyn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.novena_lyn.data.repository.AuthRepository
import com.example.novena_lyn.data.repository.RoomRepository
import com.example.novena_lyn.data.repository.UserRepository
import com.example.novena_lyn.data.service.LiveKitAudioService
import com.example.novena_lyn.ui.navigation.NovenaNavGraph
import com.example.novena_lyn.ui.theme.Novena_LYNTheme
import com.example.novena_lyn.ui.viewmodel.AuthViewModel
import com.example.novena_lyn.ui.viewmodel.CornerViewModel
import com.example.novena_lyn.ui.viewmodel.GamesViewModel
import com.example.novena_lyn.ui.viewmodel.NovenaViewModel
import com.example.novena_lyn.ui.viewmodel.RoomViewModel

class MainActivity : ComponentActivity() {

    // Repositorios y Servicios Centrales
    private val authRepository by lazy { AuthRepository() }
    private val roomRepository by lazy { RoomRepository() }
    private val liveKitAudioService by lazy { LiveKitAudioService(applicationContext) }
    private val userRepository by lazy { UserRepository(authRepository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Novena_LYNTheme {
                val navController = rememberNavController()

                // Instancias de ViewModel compartidas
                val authViewModel = viewModel { AuthViewModel(authRepository) }
                val roomViewModel = viewModel { RoomViewModel(roomRepository, authRepository, liveKitAudioService) }
                val novenaViewModel = viewModel { NovenaViewModel(authRepository) }
                val gamesViewModel = viewModel { GamesViewModel(authRepository) }
                val cornerViewModel = viewModel { CornerViewModel(userRepository, authRepository) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NovenaNavGraph(
                            navController = navController,
                            authViewModel = authViewModel,
                            roomViewModel = roomViewModel,
                            novenaViewModel = novenaViewModel,
                            gamesViewModel = gamesViewModel,
                            cornerViewModel = cornerViewModel
                        )
                    }
                }
            }
        }
    }
}
