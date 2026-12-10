package dev.veroanggra.jancukapp.ui.catalog.containers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.veroanggra.jancukapp.a2ui.GapSize

@Composable
fun ColumnGroup(
    gap: GapSize,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            when (gap) {
                GapSize.SMALL -> 6.dp
                GapSize.MEDIUM -> 12.dp
            }
        )
    ) {
        content()
    }
}
