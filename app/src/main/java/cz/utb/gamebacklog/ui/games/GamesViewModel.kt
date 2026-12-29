package cz.utb.gamebacklog.ui.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.utb.gamebacklog.GameBacklogApp
import cz.utb.gamebacklog.data.model.Game
import cz.utb.gamebacklog.data.repository.GamesRepository
import cz.utb.gamebacklog.data.repository.LoadError
import cz.utb.gamebacklog.data.repository.LoadResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** The screen is always in exactly one of these states. */
sealed interface GamesUiState {
    data object Loading : GamesUiState
    data class Success(val games: List<Game>) : GamesUiState
    data class Error(val error: LoadError) : GamesUiState
}

class GamesViewModel(private val repository: GamesRepository) : ViewModel() {

    // Only the ViewModel can change the state, the screen just reads it.
    private val _uiState = MutableStateFlow<GamesUiState>(GamesUiState.Loading)
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    init {
        loadGames()
    }

    /** Called at start and again from the "try again" button. */
    fun loadGames() {
        _uiState.value = GamesUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getGames()) {
                is LoadResult.Success -> GamesUiState.Success(result.data)
                is LoadResult.Failure -> GamesUiState.Error(result.error)
            }
        }
    }

    companion object {
        // Tells Android how to create the ViewModel, because it has a constructor parameter.
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as GameBacklogApp
                GamesViewModel(app.container.gamesRepository)
            }
        }
    }
}
