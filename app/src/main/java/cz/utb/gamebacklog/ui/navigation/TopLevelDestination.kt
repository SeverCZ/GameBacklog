package cz.utb.gamebacklog.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import cz.utb.gamebacklog.R
import kotlinx.serialization.Serializable

// Routes: each object identifies one screen in the navigation graph.
@Serializable
object GamesRoute

@Serializable
object LibraryRoute

@Serializable
object StatsRoute

/** Unlike the other routes it has a parameter, so it is a class and not an object. */
@Serializable
data class GameDetailRoute(val gameId: Int)

/** Screens available from the bottom bar, in the order they are shown. */
enum class TopLevelDestination(
    val route: Any,
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    GAMES(GamesRoute, R.string.nav_games, R.drawable.ic_games),
    LIBRARY(LibraryRoute, R.string.nav_library, R.drawable.ic_library),
    STATS(StatsRoute, R.string.nav_stats, R.drawable.ic_stats)
}
