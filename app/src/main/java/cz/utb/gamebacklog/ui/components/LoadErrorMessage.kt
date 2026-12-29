package cz.utb.gamebacklog.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cz.utb.gamebacklog.R
import cz.utb.gamebacklog.data.repository.LoadError

/** Error text with a button that tries to load the data again. */
@Composable
fun LoadErrorMessage(
    error: LoadError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(errorMessage(error)),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.try_again))
        }
    }
}

@StringRes
private fun errorMessage(error: LoadError): Int = when (error) {
    LoadError.NO_CONNECTION -> R.string.error_no_connection
    LoadError.INVALID_API_KEY -> R.string.error_invalid_api_key
    LoadError.SERVER -> R.string.error_server
}
