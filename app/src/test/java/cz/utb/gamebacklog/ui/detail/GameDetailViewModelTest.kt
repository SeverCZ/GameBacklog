package cz.utb.gamebacklog.ui.detail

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
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GameDetailViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsGameWithGivenId() = runTest {
        val viewModel = GameDetailViewModel(gameId = 7, GamesRepository(FakeRawgApi()))
        assertEquals(GameDetailUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        val state = viewModel.uiState.value as GameDetailUiState.Success
        assertEquals(7, state.game.id)
    }

    @Test
    fun noConnection_showsError() = runTest {
        val api = FakeRawgApi(exception = IOException())
        val viewModel = GameDetailViewModel(gameId = 7, GamesRepository(api))
        advanceUntilIdle()

        assertEquals(GameDetailUiState.Error(LoadError.NO_CONNECTION), viewModel.uiState.value)
    }
}
