package dev.veroanggra.jancukapp.ui.catalog

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import dev.veroanggra.jancukapp.a2ui.SemanticTone

/** The brand/semantic styling [BrandIconBadge] and [SemanticPill] draw from. */
data class BrandIconSpec(val icon: ImageVector, val background: Color)

private val brandIconSpecs = mapOf(
    "gojek" to BrandIconSpec(Icons.Outlined.TwoWheeler, Color(0xFF00AA13)),
    "grab" to BrandIconSpec(Icons.Outlined.TwoWheeler, Color(0xFF00B14F)),
    "maxim" to BrandIconSpec(Icons.Outlined.TwoWheeler, Color(0xFFE6B800)),
    "bluebird" to BrandIconSpec(Icons.Outlined.LocalTaxi, Color(0xFF004B87)),
    "note" to BrandIconSpec(Icons.Outlined.Description, Color(0xFF7D8AF5)),
    "gemini" to BrandIconSpec(Icons.Outlined.AutoAwesome, Color(0xFF8C4FFF)),
    "success" to BrandIconSpec(Icons.Outlined.CheckCircle, Color(0xFF1E9E63)),
    "route" to BrandIconSpec(Icons.Outlined.Map, Color(0xFF2F8FD1))
)

private val defaultBrandIconSpec = BrandIconSpec(Icons.Outlined.Description, Color(0xFF8E8E93))

fun brandIconSpecFor(brandKey: String): BrandIconSpec =
    brandIconSpecs[brandKey.lowercase()] ?: defaultBrandIconSpec

data class SemanticToneSpec(val background: Color, val content: Color)

fun semanticToneSpecFor(tone: SemanticTone): SemanticToneSpec = when (tone) {
    SemanticTone.SUCCESS -> SemanticToneSpec(Color(0xFFDCFCE7), Color(0xFF15803D))
    SemanticTone.INFO -> SemanticToneSpec(Color(0xFFDBEAFE), Color(0xFF1D4ED8))
    SemanticTone.WARNING -> SemanticToneSpec(Color(0xFFFEF3C7), Color(0xFFB45309))
    SemanticTone.NEUTRAL -> SemanticToneSpec(Color(0xFFF1F1F3), Color(0xFF52525B))
}
