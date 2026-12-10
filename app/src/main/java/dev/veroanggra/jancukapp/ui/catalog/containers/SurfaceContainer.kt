package dev.veroanggra.jancukapp.ui.catalog.containers

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.veroanggra.jancukapp.a2ui.ContainerVariant
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceInputGray

private val ContainerShape = RoundedCornerShape(16.dp)
private val OutlineColor = Color(0xFFE4E4E7)

/**
 * The main wrapper container — no grey chat-bubble wrapping it (A2UI
 * surfaces render directly in the transcript), so nested boxes don't pile up.
 */
@Composable
fun SurfaceContainer(
    variant: ContainerVariant,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val background = when (variant) {
        ContainerVariant.SUBTLE -> BrandSurfaceInputGray
        ContainerVariant.ELEVATED, ContainerVariant.OUTLINED -> Color.White
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .let { if (variant == ContainerVariant.ELEVATED) it.shadow(2.dp, ContainerShape) else it }
            .clip(ContainerShape)
            .background(background)
            .let {
                if (variant == ContainerVariant.OUTLINED) it.border(1.dp, OutlineColor, ContainerShape) else it
            }
            .padding(14.dp)
    ) {
        content()
    }
}
