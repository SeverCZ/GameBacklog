package cz.utb.gamebacklog.data.model

/** All information about one game, shown on the detail screen. */
data class GameDetail(
    val id: Int,
    val name: String,
    val description: String,
    val released: String?,
    val imageUrl: String?,
    val rating: Double,
    val genres: List<String>,
    val platforms: List<String>
)
