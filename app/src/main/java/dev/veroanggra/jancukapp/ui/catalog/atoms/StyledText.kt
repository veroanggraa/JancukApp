package dev.veroanggra.jancukapp.ui.catalog.atoms

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.veroanggra.jancukapp.a2ui.TextRole
import dev.veroanggra.jancukapp.ui.theme.BrandTextMuted
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import dev.veroanggra.jancukapp.ui.theme.BrandTextSecondary

/** Locks down the typography hierarchy so the agent can't improvise sizes/weights. */
@Composable
fun StyledText(text: String, role: TextRole, modifier: Modifier = Modifier) {
    val (size, weight, color) = when (role) {
        TextRole.TITLE -> Triple(15.5.sp, FontWeight.SemiBold, BrandTextPrimary)
        TextRole.SUBTITLE -> Triple(13.sp, FontWeight.Medium, BrandTextSecondary)
        TextRole.PRICE -> Triple(17.sp, FontWeight.ExtraBold, BrandTextPrimary)
        TextRole.BODY -> Triple(13.5.sp, FontWeight.Normal, BrandTextPrimary)
        TextRole.CAPTION -> Triple(12.sp, FontWeight.Normal, BrandTextMuted)
    }
    Text(text = text, fontSize = size, fontWeight = weight, color = color, modifier = modifier)
}
