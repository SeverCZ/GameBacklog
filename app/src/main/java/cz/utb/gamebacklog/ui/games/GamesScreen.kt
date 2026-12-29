package cz.utb.gamebacklog.ui.games

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.gamebacklog.R
import cz.utb.gamebacklog.data.repository.LoadError

@Composable
fun GamesScreen(
    modifier: Modifier = Modifier,
    viewModel: GamesViewModel = viewModel(factory = GamesViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_games),
            style = MaterialTheme.typography.headlineMedium
        )

        when (val state = uiState) {
            GamesUiState.Loading -> CircularProgressIndicator()

            is GamesUiState.Success -> Text(
                stringResource(R.string.games_loaded, state.games.size)
            )

            is GamesUiState.Error -> {
                Text(stringResource(errorMessage(state.error)))
                Button(onClick = viewModel::loadGames) {
                    Text(stringResource(R.string.try_again))
                }
            }
        }
    }
}

@StringRes
private fun errorMessage(error: LoadError): Int = when (error) {
    LoadError.NO_CONNECTION -> R.string.error_no_connection
    LoadError.INVALID_API_KEY -> R.string.error_invalid_api_key
    LoadError.SERVER -> R.string.error_server
}
