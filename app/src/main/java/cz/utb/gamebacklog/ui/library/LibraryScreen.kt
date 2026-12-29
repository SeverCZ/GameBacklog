package cz.utb.gamebacklog.ui.library

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.gamebacklog.R

@Composable
fun LibraryScreen(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.nav_library),
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    )
}
