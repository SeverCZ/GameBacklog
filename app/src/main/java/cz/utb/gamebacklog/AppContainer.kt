package cz.utb.gamebacklog

import cz.utb.gamebacklog.data.remote.RawgApi
import cz.utb.gamebacklog.data.remote.createRawgApi
import cz.utb.gamebacklog.data.repository.GamesRepository

/**
 * Creates and holds shared dependencies (API, database, repositories).
 * It replaces a DI framework: everything is created by hand in one place.
 */
class AppContainer {

    // lazy = created on first use, not at app start.
    private val rawgApi: RawgApi by lazy { createRawgApi(BuildConfig.RAWG_API_KEY) }

    val gamesRepository: GamesRepository by lazy { GamesRepository(rawgApi) }
}
