package cz.utb.gamebacklog

import cz.utb.gamebacklog.data.remote.GameDetailDto
import cz.utb.gamebacklog.data.remote.GameDto
import cz.utb.gamebacklog.data.remote.GameListDto
import cz.utb.gamebacklog.data.remote.RawgApi

/** Replaces the real API in tests. Set [exception] to simulate a failed request. */
class FakeRawgApi(var exception: Exception? = null) : RawgApi {

    override suspend fun getGames(page: Int, pageSize: Int): GameListDto {
        exception?.let { throw it }
        return GameListDto(results = listOf(GameDto(id = 1, name = "Portal")))
    }

    override suspend fun getGameDetail(id: Int): GameDetailDto {
        exception?.let { throw it }
        return GameDetailDto(id = id, name = "Portal")
    }
}
