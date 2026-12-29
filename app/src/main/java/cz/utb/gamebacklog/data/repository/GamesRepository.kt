package cz.utb.gamebacklog.data.repository

import cz.utb.gamebacklog.data.model.Game
import cz.utb.gamebacklog.data.model.GamesPage
import cz.utb.gamebacklog.data.remote.GameDto
import cz.utb.gamebacklog.data.remote.RawgApi

private const val PAGE_SIZE = 40

/** Provides games from RAWG. The rest of the app does not know where they come from. */
class GamesRepository(private val api: RawgApi) {

    /** Loads one page of games. Pages are numbered from 1. */
    suspend fun getGames(page: Int): LoadResult<GamesPage> = loadFromNetwork {
        val response = api.getGames(page = page, pageSize = PAGE_SIZE)
        GamesPage(
            games = response.results.map { it.toGame() },
            hasNextPage = response.next != null
        )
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
