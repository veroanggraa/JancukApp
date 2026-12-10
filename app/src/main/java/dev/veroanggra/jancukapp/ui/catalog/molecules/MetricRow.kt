package dev.veroanggra.jancukapp.ui.catalog.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import dev.veroanggra.jancukapp.ui.theme.BrandTextSecondary

/** A two-column label/value row for structured metadata (rating, session name, sent-at). */
@Composable
fun MetricRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = BrandTextSecondary)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = BrandTextPrimary)
    }
}
