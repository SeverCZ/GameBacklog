package cz.utb.gamebacklog.data.model

/** One page of the game list. RAWG returns games in pages, not all at once. */
data class GamesPage(
    val games: List<Game>,
    val hasNextPage: Boolean
)
