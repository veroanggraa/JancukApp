package dev.veroanggra.jancukapp.ui.catalog.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.veroanggra.jancukapp.a2ui.SemanticTone
import dev.veroanggra.jancukapp.ui.catalog.semanticToneSpecFor

/** A pastel status capsule — not a SuggestionChip, so it never looks like a tappable button. */
@Composable
fun SemanticPill(label: String, tone: SemanticTone, modifier: Modifier = Modifier) {
    val spec = semanticToneSpecFor(tone)
    Text(
        text = label,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Medium,
        color = spec.content,
        modifier = modifier
            .clip(CircleShape)
            .background(spec.background)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
