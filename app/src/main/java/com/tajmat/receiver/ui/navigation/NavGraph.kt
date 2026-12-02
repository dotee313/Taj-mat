package com.tajmat.receiver.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tajmat.receiver.ui.home.HomeScreen
import com.tajmat.receiver.ui.player.PlayerScreen
import com.tajmat.receiver.ui.screen.LiveScreen
import com.tajmat.receiver.ui.settings.SettingsScreen
import com.tajmat.receiver.ui.smartview.SmartViewScreen

sealed class Route(val path: String) {
    data object Home : Route("home")
    data object Player : Route("player")
    data object LiveScreen : Route("livescreen")
    data object SmartView : Route("smartview")
    data object Settings : Route("settings")
}

@Composable
fun NavGraph() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Route.Home.path) {
        composable(Route.Home.path) { HomeScreen(nav) }
        composable(Route.Player.path) { PlayerScreen(nav) }
        composable(Route.LiveScreen.path) { LiveScreen(nav) }
        composable(Route.SmartView.path) { SmartViewScreen(nav) }
        composable(Route.Settings.path) { SettingsScreen(nav) }
    }
}
