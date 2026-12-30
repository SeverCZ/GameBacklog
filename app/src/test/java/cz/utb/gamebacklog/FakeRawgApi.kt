package cz.utb.gamebacklog

import cz.utb.gamebacklog.data.remote.GameDetailDto
import cz.utb.gamebacklog.data.remote.GameDto
import cz.utb.gamebacklog.data.remote.GameListDto
import cz.utb.gamebacklog.data.remote.GenreDto
import cz.utb.gamebacklog.data.remote.GenreListDto
import cz.utb.gamebacklog.data.remote.PlatformDto
import cz.utb.gamebacklog.data.remote.PlatformListDto
import cz.utb.gamebacklog.data.remote.RawgApi

/**
 * Replaces the real API in tests. It has two pages: Portal, and Portal with Half-Life.
 * Set [exception] to simulate a failed request.
 */
class FakeRawgApi(var exception: Exception? = null) : RawgApi {

    /** Search texts of all received requests. */
    val searches = mutableListOf<String?>()

    /** Genre and platform of the last request for games. */
    var lastGenreId: Int? = null
    var lastPlatformId: Int? = null

    override suspend fun getGames(
        page: Int,
        pageSize: Int,
        search: String?,
        genreId: Int?,
        platformId: Int?
    ): GameListDto {
        searches += search
        lastGenreId = genreId
        lastPlatformId = platformId
        exception?.let { throw it }
        val portal = GameDto(id = 1, name = "Portal", added = 10)
        val halfLife = GameDto(id = 2, name = "Half-Life", added = 20)
        return if (page == 1) {
            GameListDto(next = "page 2", results = listOf(portal))
        } else {
            GameListDto(next = null, results = listOf(portal, halfLife))
        }
    }

    override suspend fun getGameDetail(id: Int): GameDetailDto {
        exception?.let { throw it }
        return GameDetailDto(id = id, name = "Portal")
    }

    override suspend fun getGenres(): GenreListDto {
        exception?.let { throw it }
        return GenreListDto(listOf(GenreDto(id = 4, name = "Action")))
    }

    override suspend fun getPlatforms(): PlatformListDto {
        exception?.let { throw it }
        return PlatformListDto(listOf(PlatformDto(id = 1, name = "PC")))
    }
}
