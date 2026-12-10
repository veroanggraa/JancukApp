package dev.veroanggra.jancukapp.ui.catalog.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.veroanggra.jancukapp.ui.catalog.brandIconSpecFor

/** A 40dp colored icon box per brand/semantic key (gojek, grab, maxim, bluebird, note, success, route). */
@Composable
fun BrandIconBadge(brandKey: String, modifier: Modifier = Modifier) {
    val spec = brandIconSpecFor(brandKey)
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(spec.background),
        contentAlignment = Alignment.Center
    ) {
        Icon(spec.icon, contentDescription = brandKey, tint = Color.White)
    }
}
