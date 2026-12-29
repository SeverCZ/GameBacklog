package cz.utb.gamebacklog.data.repository

import cz.utb.gamebacklog.data.model.Game
import cz.utb.gamebacklog.data.remote.GameDto
import cz.utb.gamebacklog.data.remote.RawgApi

private const val PAGE_SIZE = 40

/** Provides games from RAWG. The rest of the app does not know where they come from. */
class GamesRepository(private val api: RawgApi) {

    suspend fun getGames(): LoadResult<List<Game>> = loadFromNetwork {
        api.getGames(page = 1, pageSize = PAGE_SIZE).results.map { it.toGame() }
    }
}

private fun GameDto.toGame() = Game(
    id = id,
    name = name,
    released = released,
    imageUrl = imageUrl,
    rating = rating,
    genres = genres.map { it.name }
)
