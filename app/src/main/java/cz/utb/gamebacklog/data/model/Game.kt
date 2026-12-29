package cz.utb.gamebacklog.data.model

/** Game as the app works with it, independent of the RAWG response format. */
data class Game(
    val id: Int,
    val name: String,
    val released: String?,
    val imageUrl: String?,
    val rating: Double,
    val genres: List<String>
)
