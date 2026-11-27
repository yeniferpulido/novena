package com.example.novena_lyn.ui.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object CreateRoom : Screen("create_room")
    object JoinRoom : Screen("join_room")
    object Room : Screen("room/{roomId}") {
        fun createRoute(roomId: String): String = "room/$roomId"
    }
    object Novena : Screen("novena?day={day}&roomId={roomId}") {
        fun createRoute(day: Int = 1, roomId: String = ""): String = "novena?day=$day&roomId=$roomId"
    }
    object Games : Screen("games")
    object Bingo : Screen("games/bingo")
    object Trivia : Screen("games/trivia")
    object AguinaldosQuickPlay : Screen("games/aguinaldos")
    object ChristmasFeast : Screen("feast")
    object DecorateCorner : Screen("corner")
}
