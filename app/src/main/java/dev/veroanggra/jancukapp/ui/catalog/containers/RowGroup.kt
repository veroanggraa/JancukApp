package dev.veroanggra.jancukapp.ui.catalog.containers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.veroanggra.jancukapp.a2ui.RowDistribution

@Composable
fun RowGroup(
    distribution: RowDistribution,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = when (distribution) {
            RowDistribution.START -> Arrangement.spacedBy(8.dp)
            RowDistribution.SPACE_BETWEEN -> Arrangement.SpaceBetween
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}
