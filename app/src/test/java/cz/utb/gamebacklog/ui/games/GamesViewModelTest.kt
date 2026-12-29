package cz.utb.gamebacklog.ui.games

import cz.utb.gamebacklog.FakeRawgApi
import cz.utb.gamebacklog.data.repository.GamesRepository
import cz.utb.gamebacklog.data.repository.LoadError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
}
