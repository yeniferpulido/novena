package com.example.novena_lyn.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.novena_lyn.ui.screens.auth.AuthScreen
import com.example.novena_lyn.ui.screens.corner.DecorateCornerScreen
import com.example.novena_lyn.ui.screens.feast.ChristmasFeastScreen
import com.example.novena_lyn.ui.screens.games.AguinaldosQuickPlayScreen
import com.example.novena_lyn.ui.screens.games.BingoScreen
import com.example.novena_lyn.ui.screens.games.GamesScreen
import com.example.novena_lyn.ui.screens.games.TriviaScreen
import com.example.novena_lyn.ui.screens.home.HomeScreen
import com.example.novena_lyn.ui.screens.novena.NovenaScreen
import com.example.novena_lyn.ui.screens.room.CreateRoomScreen
import com.example.novena_lyn.ui.screens.room.JoinRoomScreen
import com.example.novena_lyn.ui.screens.room.RoomScreen
import com.example.novena_lyn.ui.screens.welcome.WelcomeScreen
import com.example.novena_lyn.ui.viewmodel.AuthViewModel
import com.example.novena_lyn.ui.viewmodel.CornerViewModel
import com.example.novena_lyn.ui.viewmodel.GamesViewModel
import com.example.novena_lyn.ui.viewmodel.NovenaViewModel
import com.example.novena_lyn.ui.viewmodel.RoomViewModel

@Composable
fun NovenaNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    roomViewModel: RoomViewModel,
    novenaViewModel: NovenaViewModel,
    gamesViewModel: GamesViewModel,
    cornerViewModel: CornerViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = {
                    navController.navigate("${Screen.Auth.route}?tab=0")
                },
                onNavigateToRegister = {
                    navController.navigate("${Screen.Auth.route}?tab=1")
                },
                onContinueAsGuest = {
                    authViewModel.loginAsGuest("Parrandero Navideño", "gorro_santa")
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Screen.Auth.route}?tab={tab}",
            arguments = listOf(navArgument("tab") {
                type = NavType.IntType
                defaultValue = 0
            })
        ) { backStackEntry ->
            val initialTab = backStackEntry.arguments?.getInt("tab") ?: 0
            AuthScreen(
                viewModel = authViewModel,
                initialTab = initialTab,
                onAuthSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                onCreateRoom = { navController.navigate(Screen.CreateRoom.route) },
                onJoinRoom = { navController.navigate(Screen.JoinRoom.route) },
                onOpenNovena = { navController.navigate(Screen.Novena.createRoute(day = 1)) },
                onOpenGames = { navController.navigate(Screen.Games.route) },
                onOpenFeast = { navController.navigate(Screen.ChristmasFeast.route) },
                onOpenCorner = { navController.navigate(Screen.DecorateCorner.route) },
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CreateRoom.route) {
            CreateRoomScreen(
                roomViewModel = roomViewModel,
                onRoomCreated = { roomId ->
                    navController.navigate(Screen.Room.createRoute(roomId)) {
                        popUpTo(Screen.CreateRoom.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.JoinRoom.route) {
            JoinRoomScreen(
                roomViewModel = roomViewModel,
                onRoomJoined = { roomId ->
                    navController.navigate(Screen.Room.createRoute(roomId)) {
                        popUpTo(Screen.JoinRoom.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Room.route,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            RoomScreen(
                roomId = roomId,
                roomViewModel = roomViewModel,
                onOpenNovena = { day, rId ->
                    navController.navigate(Screen.Novena.createRoute(day = day, roomId = rId))
                },
                onLeaveRoom = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = Screen.Novena.route,
            arguments = listOf(
                navArgument("day") {
                    type = NavType.IntType
                    defaultValue = 1
                },
                navArgument("roomId") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val day = backStackEntry.arguments?.getInt("day") ?: 1
            val roomId = backStackEntry.arguments?.getString("roomId")
            NovenaScreen(
                day = day,
                roomId = roomId,
                novenaViewModel = novenaViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Games.route) {
            GamesScreen(
                onNavigateToBingo = { navController.navigate(Screen.Bingo.route) },
                onNavigateToTrivia = { navController.navigate(Screen.Trivia.route) },
                onNavigateToAguinaldos = { gameName ->
                    navController.navigate("${Screen.AguinaldosQuickPlay.route}?title=$gameName")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Bingo.route) {
            BingoScreen(
                gamesViewModel = gamesViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Trivia.route) {
            TriviaScreen(
                gamesViewModel = gamesViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Screen.AguinaldosQuickPlay.route}?title={title}",
            arguments = listOf(navArgument("title") {
                type = NavType.StringType
                defaultValue = "Tres Pies"
            })
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: "Tres Pies"
            AguinaldosQuickPlayScreen(
                gameTitle = title,
                gamesViewModel = gamesViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ChristmasFeast.route) {
            ChristmasFeastScreen(
                cornerViewModel = cornerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.DecorateCorner.route) {
            DecorateCornerScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
