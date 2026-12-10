package dev.veroanggra.jancukapp.ui.catalog.atoms

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.veroanggra.jancukapp.a2ui.TriggerStyle
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceIconCircle
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import dev.veroanggra.jancukapp.ui.theme.CtaGradientBrush

private const val FALLBACK_DESTINATION_LABEL = "Venue DevFest Surabaya"

/**
 * The agent's only interactive atom. [intentAction] is a small open set the
 * model picks from (LAUNCH_RIDE / COPY_TEXT / SHARE_NOTE / HANDOFF_GEMINI
 * today); unknown actions fail soft via [onShowMessage] instead of crashing
 * the card.
 */
@Composable
fun ActionTrigger(
    label: String,
    style: TriggerStyle,
    intentAction: String,
    payload: Map<String, String>,
    onShowMessage: (String) -> Unit,
    onSendQuickPrompt: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val onClick: () -> Unit = {
        when (intentAction) {
            "LAUNCH_RIDE" -> launchRide(context, payload, onShowMessage)
            "COPY_TEXT" -> {
                clipboard.setText(AnnotatedString(payload["text"].orEmpty()))
                onShowMessage("Wis dicopy, Cuk!")
            }
            "SHARE_NOTE" -> {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, payload["text"].orEmpty())
                }
                context.startActivity(Intent.createChooser(sendIntent, label))
            }
            "HANDOFF_GEMINI" -> handoffToGemini(context, payload, onShowMessage)
            "SEND_PROMPT" -> onSendQuickPrompt(payload["text"].orEmpty())
            else -> onShowMessage("Aksi \"$label\" durung didukung, Cuk.")
        }
    }

    when (style) {
        TriggerStyle.PRIMARY -> Button(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = modifier
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CtaGradientBrush)
        ) {
            Text(
                label,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }

        TriggerStyle.TONAL -> Button(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandSurfaceIconCircle,
                contentColor = BrandTextPrimary
            ),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            modifier = modifier.heightIn(min = 40.dp)
        ) {
            Text(
                label,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        TriggerStyle.ICON -> IconButton(onClick = onClick, modifier = modifier.size(36.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = label, tint = BrandTextPrimary)
        }
    }
}

private const val GEMINI_APP_PACKAGE = "com.google.android.apps.bard"

private fun handoffToGemini(context: Context, payload: Map<String, String>, onShowMessage: (String) -> Unit) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage(GEMINI_APP_PACKAGE)
        putExtra(Intent.EXTRA_TEXT, payload["text"].orEmpty())
    }
    try {
        context.startActivity(sendIntent)
    } catch (e: ActivityNotFoundException) {
        onShowMessage("Aplikasi Google Gemini durung diinstal, Cuk.")
    }
}

private fun launchRide(context: Context, payload: Map<String, String>, onShowMessage: (String) -> Unit) {
    val launchIntent = payload["packageName"]?.let { context.packageManager.getLaunchIntentForPackage(it) }
    if (launchIntent != null) {
        context.startActivity(launchIntent)
        return
    }
    val label = payload["destinationLabel"]?.takeIf { it.isNotBlank() } ?: FALLBACK_DESTINATION_LABEL
    onShowMessage("Membuka $label lewat Maps, Cuk...")
    context.startActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(label)}"))
    )
}
