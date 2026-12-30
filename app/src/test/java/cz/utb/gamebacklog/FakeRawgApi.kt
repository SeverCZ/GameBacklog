package cz.utb.gamebacklog

import cz.utb.gamebacklog.data.remote.GameDetailDto
import cz.utb.gamebacklog.data.remote.GameDto
import cz.utb.gamebacklog.data.remote.GameListDto
import cz.utb.gamebacklog.data.remote.RawgApi

/**
 * Replaces the real API in tests. It has two pages: Portal, and Portal with Half-Life.
 * Set [exception] to simulate a failed request.
 */
class FakeRawgApi(var exception: Exception? = null) : RawgApi {

    /** Search texts of all received requests. */
    val searches = mutableListOf<String?>()

    override suspend fun getGames(page: Int, pageSize: Int, search: String?): GameListDto {
        searches += search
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
}
