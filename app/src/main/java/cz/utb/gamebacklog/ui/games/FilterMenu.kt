package cz.utb.gamebacklog.ui.games

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import cz.utb.gamebacklog.R
import cz.utb.gamebacklog.data.model.FilterOption

/**
 * Chip that opens a menu with options. It shows the selected option,
 * or [label] when nothing is selected.
 */
@Composable
fun FilterMenu(
    label: String,
    options: List<FilterOption>,
    selected: FilterOption?,
    onSelect: (FilterOption?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Only this chip needs to know whether its menu is open, so it is not in the ViewModel.
    var isExpanded by remember { mutableStateOf(false) }

    fun select(option: FilterOption?) {
        isExpanded = false
        onSelect(option)
    }

    // The menu is positioned next to its parent, which is this Box.
    Box(modifier = modifier) {
        FilterChip(
            selected = selected != null,
            onClick = { isExpanded = true },
            // Options are not available until they are loaded.
            enabled = options.isNotEmpty(),
            label = { Text(selected?.name ?: label) },
            trailingIcon = {
                Icon(painterResource(R.drawable.ic_arrow_drop_down), contentDescription = null)
            }
        )
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.filter_all)) },
                onClick = { select(null) }
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.name) },
                    onClick = { select(option) }
                )
            }
        }
    }
}
