package cz.utb.gamebacklog.data.repository

import cz.utb.gamebacklog.FakeRawgApi
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class GamesRepositoryTest {

    @Test
    fun success_returnsGames() = runTest {
        val result = GamesRepository(FakeRawgApi()).getGames(page = 1) as LoadResult.Success

        assertEquals("Portal", result.data.games.single().name)
    }

    @Test
    fun ioException_isNoConnection() = runTest {
        assertFailure(LoadError.NO_CONNECTION, IOException())
    }

    @Test
    fun http401_isInvalidApiKey() = runTest {
        assertFailure(LoadError.INVALID_API_KEY, httpException(401))
    }

    @Test
    fun http500_isServerError() = runTest {
        assertFailure(LoadError.SERVER, httpException(500))
    }

    private suspend fun assertFailure(expected: LoadError, exception: Exception) {
        val result = GamesRepository(FakeRawgApi(exception)).getGames(page = 1)
        assertEquals(LoadResult.Failure(expected), result)
    }

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))
}
