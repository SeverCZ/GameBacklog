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
        val result = GamesRepository(FakeRawgApi()).getGames(page = 1, searchQuery = "") as LoadResult.Success

        assertEquals("Portal", result.data.games.single().name)
    }

    @Test
    fun oneWordSearch_putsPopularGamesFirst() = runTest {
        assertEquals(listOf("Half-Life", "Portal"), search("witcher "))
    }

    @Test
    fun moreWordsSearch_keepsOrderFromApi() = runTest {
        assertEquals(listOf("Portal", "Half-Life"), search("hogwarts legacy"))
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

    /** Names of the found games. The second page of the fake API contains two games. */
    private suspend fun search(query: String): List<String> {
        val result = GamesRepository(FakeRawgApi()).getGames(page = 2, searchQuery = query)
        return (result as LoadResult.Success).data.games.map { it.name }
    }

    private suspend fun assertFailure(expected: LoadError, exception: Exception) {
        val result = GamesRepository(FakeRawgApi(exception)).getGames(page = 1, searchQuery = "")
        assertEquals(LoadResult.Failure(expected), result)
    }

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))
}
