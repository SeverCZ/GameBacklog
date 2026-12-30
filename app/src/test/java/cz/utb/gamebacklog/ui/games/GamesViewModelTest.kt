package cz.utb.gamebacklog.ui.games

import cz.utb.gamebacklog.FakeRawgApi
import cz.utb.gamebacklog.data.repository.GamesRepository
import cz.utb.gamebacklog.data.repository.LoadError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GamesViewModelTest {

    // viewModelScope runs on the main thread, which does not exist in unit tests.
    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsLoading_thenShowsGames() = runTest {
        val viewModel = GamesViewModel(GamesRepository(FakeRawgApi()))
        assertEquals(GamesUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is GamesUiState.Success)
    }

    @Test
    fun error_canBeRetried() = runTest {
        val api = FakeRawgApi(exception = IOException())
        val viewModel = GamesViewModel(GamesRepository(api))
        advanceUntilIdle()
        assertEquals(GamesUiState.Error(LoadError.NO_CONNECTION), viewModel.uiState.value)

        api.exception = null
        viewModel.loadGames()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is GamesUiState.Success)
    }

    @Test
    fun nextPage_isAddedWithoutDuplicates() = runTest {
        val viewModel = GamesViewModel(GamesRepository(FakeRawgApi()))
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value as GamesUiState.Success
        assertEquals(listOf("Portal", "Half-Life"), state.games.map { it.name })
        assertFalse(state.hasNextPage)
    }

    @Test
    fun nextPageError_keepsLoadedGames() = runTest {
        val api = FakeRawgApi()
        val viewModel = GamesViewModel(GamesRepository(api))
        advanceUntilIdle()

        api.exception = IOException()
        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value as GamesUiState.Success
        assertEquals(1, state.games.size)
        assertEquals(LoadError.NO_CONNECTION, state.nextPageError)
    }

    @Test
    fun typing_sendsOnlyOneRequest() = runTest {
        val api = FakeRawgApi()
        val viewModel = GamesViewModel(GamesRepository(api))
        advanceUntilIdle()

        viewModel.onSearchQueryChange("p")
        advanceTimeBy(100)
        viewModel.onSearchQueryChange("po")
        advanceTimeBy(100)
        viewModel.onSearchQueryChange("portal ")
        advanceUntilIdle()

        // null = the first load without searching
        assertEquals(listOf(null, "portal"), api.searches)
    }

    @Test
    fun nextPage_keepsSearchQuery() = runTest {
        val api = FakeRawgApi()
        val viewModel = GamesViewModel(GamesRepository(api))
        viewModel.onSearchQueryChange("portal")
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(listOf<String?>("portal", "portal"), api.searches)
    }

    @Test
    fun filters_areSentToApi_andCanBeCleared() = runTest {
        val api = FakeRawgApi()
        val viewModel = GamesViewModel(GamesRepository(api))
        advanceUntilIdle()
        val filters = viewModel.filters.value

        viewModel.onGenreSelect(filters.genres.single())
        viewModel.onPlatformSelect(filters.platforms.single())
        advanceUntilIdle()
        assertEquals(4, api.lastGenreId)
        assertEquals(1, api.lastPlatformId)

        viewModel.onGenreSelect(null)
        advanceUntilIdle()
        assertNull(api.lastGenreId)
        assertEquals(1, api.lastPlatformId)
    }

    @Test
    fun filterOptions_areLoadedAgainAfterError() = runTest {
        val api = FakeRawgApi(exception = IOException())
        val viewModel = GamesViewModel(GamesRepository(api))
        advanceUntilIdle()
        assertTrue(viewModel.filters.value.genres.isEmpty())

        api.exception = null
        viewModel.loadGames()
        advanceUntilIdle()
        assertEquals(1, viewModel.filters.value.genres.size)
    }
}
