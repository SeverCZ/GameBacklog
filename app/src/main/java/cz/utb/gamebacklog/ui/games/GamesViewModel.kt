package cz.utb.gamebacklog.ui.games

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val SEARCH_DELAY_MILLIS = 500L

/** The screen is always in exactly one of these states. */
sealed interface GamesUiState {
    data object Loading : GamesUiState
    data class Success(
        val games: List<Game>,
        val hasNextPage: Boolean,
        // Error of loading the next page. The games loaded so far stay visible.
        val nextPageError: LoadError? = null
    ) : GamesUiState
    data class Error(val error: LoadError) : GamesUiState
}

class GamesViewModel(private val repository: GamesRepository) : ViewModel() {

    // Only the ViewModel can change the state, the screen just reads it.
    private val _uiState = MutableStateFlow<GamesUiState>(GamesUiState.Loading)
    val uiState: StateFlow<GamesUiState> = _uiState.asStateFlow()

    // Text field content is Compose state, because StateFlow could deliver fast typing late.
    var searchQuery by mutableStateOf("")
        private set

    private var lastLoadedPage = 0
    private var isLoadingNextPage = false

    // The running request. It is cancelled when a new search makes it outdated.
    private var loadJob: Job? = null

    init {
        loadGames()
    }

    /** Waits for a pause in typing, so that a request is not sent for every letter. */
    fun onSearchQueryChange(query: String) {
        searchQuery = query
        loadFirstPage(delayMillis = SEARCH_DELAY_MILLIS)
    }

    /** Called at start and again from the "try again" button. */
    fun loadGames() {
        loadFirstPage(delayMillis = 0)
    }

    private fun loadFirstPage(delayMillis: Long) {
        loadJob?.cancel()
        isLoadingNextPage = false
        _uiState.value = GamesUiState.Loading
        loadJob = viewModelScope.launch {
            delay(delayMillis)
            _uiState.value = when (val result = repository.getGames(page = 1, searchQuery)) {
                is LoadResult.Success -> {
                    lastLoadedPage = 1
                    GamesUiState.Success(result.data.games, result.data.hasNextPage)
                }
                is LoadResult.Failure -> GamesUiState.Error(result.error)
            }
        }
    }

    /** Adds the next page to the end of the list. Called when the user scrolls to the end. */
    fun loadNextPage() {
        val current = _uiState.value as? GamesUiState.Success ?: return
        if (!current.hasNextPage || isLoadingNextPage) return

        isLoadingNextPage = true
        _uiState.value = current.copy(nextPageError = null)
        loadJob = viewModelScope.launch {
            _uiState.value = when (val result = repository.getGames(lastLoadedPage + 1, searchQuery)) {
                is LoadResult.Success -> {
                    lastLoadedPage++
                    // RAWG can return the same game on two pages, so duplicates are removed.
                    val allGames = (current.games + result.data.games).distinctBy { it.id }
                    GamesUiState.Success(allGames, result.data.hasNextPage)
                }
                is LoadResult.Failure -> current.copy(nextPageError = result.error)
            }
            isLoadingNextPage = false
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
