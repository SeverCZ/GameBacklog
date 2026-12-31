package cz.utb.gamebacklog.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomBar(navController: NavHostController) {
    // Recomposes the bar whenever the current screen changes.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Screens opened from a tab, like the game detail, do not show the bar.
    val isTabOpen = TopLevelDestination.entries.any { currentDestination.isAt(it) }
    if (!isTabOpen) return

    NavigationBar {
        TopLevelDestination.entries.forEach { item ->
            NavigationBarItem(
                selected = currentDestination.isAt(item),
                onClick = { navController.navigateToTab(item.route) },
                icon = {
                    // The label below already describes the item for screen readers.
                    Icon(painterResource(item.icon), contentDescription = null)
                },
                label = { Text(stringResource(item.label)) }
            )
        }
    }
}

private fun NavDestination?.isAt(item: TopLevelDestination): Boolean =
    this?.hasRoute(item.route::class) == true

private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        // Keep only the start screen below the tab, so Back does not go through every visited tab.
        popUpTo(graph.findStartDestination().id) { saveState = true }
        // Tapping the selected tab again does not open a second copy.
        launchSingleTop = true
        // Returning to a tab restores its previous state, e.g. scroll position.
        restoreState = true
    }
}
