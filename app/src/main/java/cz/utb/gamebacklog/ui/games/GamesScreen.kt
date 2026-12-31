package cz.utb.gamebacklog.ui.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.gamebacklog.R
import cz.utb.gamebacklog.data.repository.LoadError
import cz.utb.gamebacklog.ui.components.GameCard
import cz.utb.gamebacklog.ui.components.LoadErrorMessage

@Composable
fun GamesScreen(
    onGameClick: (gameId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GamesViewModel = viewModel(factory = GamesViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.nav_games),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        SearchField(
            query = viewModel.searchQuery,
            onQueryChange = viewModel::onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterMenu(
                label = stringResource(R.string.filter_genre),
                options = filters.genres,
                selected = filters.selectedGenre,
                onSelect = viewModel::onGenreSelect
            )
            FilterMenu(
                label = stringResource(R.string.filter_platform),
                options = filters.platforms,
                selected = filters.selectedPlatform,
                onSelect = viewModel::onPlatformSelect
            )
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                GamesUiState.Loading -> CircularProgressIndicator()

                is GamesUiState.Success -> if (state.games.isEmpty()) {
                    Text(stringResource(R.string.search_no_results))
                } else {
                    GameList(state, onGameClick, onLoadNextPage = viewModel::loadNextPage)
                }

                is GamesUiState.Error -> LoadErrorMessage(
                    error = state.error,
                    onRetry = viewModel::loadGames
                )
            }
        }
    }
}

@Composable
private fun GameList(
    state: GamesUiState.Success,
    onGameClick: (gameId: Int) -> Unit,
    onLoadNextPage: () -> Unit
) {
    // LazyColumn creates only the cards that are visible on the screen.
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(state.games, key = { it.id }) { game ->
            GameCard(game, onClick = { onGameClick(game.id) })
        }
        if (state.hasNextPage) {
            item {
                NextPageFooter(state.games.size, state.nextPageError, onLoadNextPage)
            }
        }
    }
}

/** Last item of the list. When it appears, the user is at the end and the next page is loaded. */
@Composable
private fun NextPageFooter(gameCount: Int, error: LoadError?, onLoadNextPage: () -> Unit) {
    if (error != null) {
        LoadErrorMessage(error, onRetry = onLoadNextPage, modifier = Modifier.fillMaxWidth())
    } else {
        // Runs when the footer appears, and again if it is still visible after more games are added.
        LaunchedEffect(gameCount) { onLoadNextPage() }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
    }
}
