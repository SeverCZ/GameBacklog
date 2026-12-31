package cz.utb.gamebacklog.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.gamebacklog.R
import cz.utb.gamebacklog.data.model.GameDetail
import cz.utb.gamebacklog.ui.components.GameImage
import cz.utb.gamebacklog.ui.components.LoadErrorMessage
import cz.utb.gamebacklog.ui.components.Rating
import cz.utb.gamebacklog.ui.components.formatReleaseDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameDetailViewModel = viewModel(factory = GameDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.detail_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                GameDetailUiState.Loading -> CircularProgressIndicator()

                is GameDetailUiState.Success -> GameDetailContent(state.game)

                is GameDetailUiState.Error -> LoadErrorMessage(
                    error = state.error,
                    onRetry = viewModel::loadGame
                )
            }
        }
    }
}

@Composable
private fun GameDetailContent(game: GameDetail) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GameImage(
            imageUrl = game.imageUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = game.name, style = MaterialTheme.typography.headlineMedium)
            // RAWG sends 0 for games nobody has rated yet.
            if (game.rating > 0) {
                Rating(game.rating)
            }
            InfoRow(
                label = stringResource(R.string.detail_released),
                value = game.released?.let { formatReleaseDate(it) }
                    ?: stringResource(R.string.release_unknown)
            )
            if (game.genres.isNotEmpty()) {
                InfoRow(stringResource(R.string.detail_genres), game.genres.joinToString())
            }
            if (game.platforms.isNotEmpty()) {
                InfoRow(stringResource(R.string.detail_platforms), game.platforms.joinToString())
            }
            InfoRow(
                label = stringResource(R.string.detail_description),
                value = game.description.ifBlank { stringResource(R.string.description_missing) }
            )
        }
    }
}

/** Small label with a value below it. */
@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
