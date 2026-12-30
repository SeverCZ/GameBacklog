package cz.utb.gamebacklog.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// DTO = data transfer object. These classes copy the shape of the RAWG JSON
// and contain only the fields the app needs.

/** One page of the game list. */
@Serializable
data class GameListDto(
    // URL of the next page, null on the last page.
    val next: String? = null,
    val results: List<GameDto> = emptyList()
)

@Serializable
data class GameDto(
    val id: Int,
    val name: String,
    // Date as text, e.g. "2013-09-17". Null when the date is not known.
    val released: String? = null,
    @SerialName("background_image") val imageUrl: String? = null,
    val rating: Double = 0.0,
    // How many RAWG users have the game, used as its popularity.
    val added: Int = 0,
    val genres: List<GenreDto> = emptyList()
)

@Serializable
data class GameDetailDto(
    val id: Int,
    val name: String,
    // Description without HTML tags.
    @SerialName("description_raw") val description: String = "",
    val released: String? = null,
    @SerialName("background_image") val imageUrl: String? = null,
    val rating: Double = 0.0,
    val genres: List<GenreDto> = emptyList(),
    @SerialName("parent_platforms") val platforms: List<PlatformWrapperDto> = emptyList()
)

@Serializable
data class GenreDto(
    val id: Int,
    val name: String
)

@Serializable
data class GenreListDto(
    val results: List<GenreDto> = emptyList()
)

@Serializable
data class PlatformListDto(
    val results: List<PlatformDto> = emptyList()
)

/** RAWG wraps every platform in an extra object: { "platform": { ... } }. */
@Serializable
data class PlatformWrapperDto(
    val platform: PlatformDto
)

@Serializable
data class PlatformDto(
    val id: Int,
    val name: String
)
