package cz.utb.gamebacklog.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import cz.utb.gamebacklog.GameBacklogApp
import cz.utb.gamebacklog.data.model.GameDetail
import cz.utb.gamebacklog.data.repository.GamesRepository
import cz.utb.gamebacklog.data.repository.LoadError
import cz.utb.gamebacklog.data.repository.LoadResult
import cz.utb.gamebacklog.ui.navigation.GameDetailRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface GameDetailUiState {
    data object Loading : GameDetailUiState
    data class Success(val game: GameDetail) : GameDetailUiState
    data class Error(val error: LoadError) : GameDetailUiState
}

class GameDetailViewModel(
    private val gameId: Int,
    private val repository: GamesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GameDetailUiState>(GameDetailUiState.Loading)
    val uiState: StateFlow<GameDetailUiState> = _uiState.asStateFlow()

    init {
        loadGame()
    }

    /** Called at start and again from the "try again" button. */
    fun loadGame() {
        _uiState.value = GameDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getGameDetail(gameId)) {
                is LoadResult.Success -> GameDetailUiState.Success(result.data)
                is LoadResult.Failure -> GameDetailUiState.Error(result.error)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GameBacklogApp
                // Navigation stores the route parameters in the SavedStateHandle.
                val route = createSavedStateHandle().toRoute<GameDetailRoute>()
                GameDetailViewModel(route.gameId, app.container.gamesRepository)
            }
        }
    }
}
