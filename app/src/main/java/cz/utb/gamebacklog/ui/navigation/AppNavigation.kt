package cz.utb.gamebacklog.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.gamebacklog.ui.detail.GameDetailScreen
import cz.utb.gamebacklog.ui.games.GamesScreen
import cz.utb.gamebacklog.ui.library.LibraryScreen
import cz.utb.gamebacklog.ui.stats.StatsScreen

/** Root of the UI: bottom bar and the currently opened screen above it. */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = GamesRoute,
            modifier = Modifier
                .padding(innerPadding)
                // Tells the screens that space for the system bars is already added.
                .consumeWindowInsets(innerPadding)
        ) {
            composable<GamesRoute> {
                GamesScreen(
                    onGameClick = { gameId ->
                        // launchSingleTop: a quick double tap opens the detail only once.
                        navController.navigate(GameDetailRoute(gameId)) { launchSingleTop = true }
                    }
                )
            }
            composable<LibraryRoute> { LibraryScreen() }
            composable<StatsRoute> { StatsScreen() }
            composable<GameDetailRoute> {
                GameDetailScreen(onBack = { navController.navigateUp() })
            }
        }
    }
}
