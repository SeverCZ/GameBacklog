package cz.utb.gamebacklog.data.repository

import cz.utb.gamebacklog.data.model.FilterOption
import cz.utb.gamebacklog.data.model.Game
import cz.utb.gamebacklog.data.model.GameDetail
import cz.utb.gamebacklog.data.model.GamesPage
import cz.utb.gamebacklog.data.remote.GameDetailDto
import cz.utb.gamebacklog.data.remote.GameDto
import cz.utb.gamebacklog.data.remote.RawgApi

private const val PAGE_SIZE = 40

/** Provides games from RAWG. The rest of the app does not know where they come from. */
class GamesRepository(private val api: RawgApi) {

    /**
     * Loads one page of games. Pages are numbered from 1.
     * An empty [searchQuery] means all games, a null filter means all genres or platforms.
     */
    suspend fun getGames(
        page: Int,
        searchQuery: String,
        genreId: Int? = null,
        platformId: Int? = null
    ): LoadResult<GamesPage> = loadFromNetwork {
        val search = searchQuery.trim()
        val response = api.getGames(
            page = page,
            pageSize = PAGE_SIZE,
            search = search.ifEmpty { null },
            genreId = genreId,
            platformId = platformId
        )
        // RAWG sorts search results by similarity of the name. That works well for more words
        // ("hogwarts legacy"), but one word ("witcher") matches many unknown games equally,
        // so then the most popular games of the page go first.
        val isOneWordSearch = search.isNotEmpty() && !search.contains(" ")
        val results = if (isOneWordSearch) {
            response.results.sortedByDescending { it.added }
        } else {
            response.results
        }
        GamesPage(
            games = results.map { it.toGame() },
            hasNextPage = response.next != null
        )
    }

    suspend fun getGameDetail(id: Int): LoadResult<GameDetail> = loadFromNetwork {
        api.getGameDetail(id).toGameDetail()
    }

    suspend fun getGenres(): LoadResult<List<FilterOption>> = loadFromNetwork {
        api.getGenres().results.map { FilterOption(it.id, it.name) }
    }

    suspend fun getPlatforms(): LoadResult<List<FilterOption>> = loadFromNetwork {
        api.getPlatforms().results.map { FilterOption(it.id, it.name) }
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

private fun GameDetailDto.toGameDetail() = GameDetail(
    id = id,
    name = name,
    description = description,
    released = released,
    imageUrl = imageUrl,
    rating = rating,
    genres = genres.map { it.name },
    platforms = platforms.map { it.platform.name }
)
