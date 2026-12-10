package dev.veroanggra.jancukapp.ui.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import dev.veroanggra.jancukapp.ui.catalog.JancukA2UICatalog
import dev.veroanggra.jancukapp.ui.theme.AvatarGradientBrush
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceInputGray
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import dev.veroanggra.jancukapp.ui.theme.BrandTextSecondary

/**
 * The dynamic A2UI rendering area: a transcript of user turns and agent
 * replies, where structured agent replies go through JancukA2UICatalog.
 */
@Composable
fun A2UISurface(
    messages: List<ChatMessage>,
    onShowMessage: (String) -> Unit,
    onSendQuickPrompt: (String) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(messages, key = { it.id }) { message ->
            when (message) {
                is ChatMessage.UserText -> UserBubble(message)
                is ChatMessage.AgentText -> AgentTurn(copyText = message.text, onShowMessage = onShowMessage) {
                    AgentTextBubble(message.text)
                }
                is ChatMessage.AgentComponent -> AgentTurn(copyText = null, onShowMessage = onShowMessage) {
                    JancukA2UICatalog.Render(message.component, onShowMessage, onSendQuickPrompt)
                }
            }
        }
    }
}

@Composable
private fun UserBubble(message: ChatMessage.UserText) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BrandSurfaceInputGray)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            message.imageUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            if (message.text.isNotBlank()) {
                Text(message.text, fontSize = 13.sp, color = BrandTextSecondary)
            }
        }
    }
}

@Composable
private fun AgentTurn(
    copyText: String?,
    onShowMessage: (String) -> Unit,
    content: @Composable () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(AvatarGradientBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Android,
                contentDescription = "J.A.N.C.U.K.",
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
        Column(modifier = Modifier.padding(start = 10.dp)) {
            content()
            MessageActionIcons(copyText = copyText, onShowMessage = onShowMessage)
        }
    }
}

@Composable
private fun AgentTextBubble(text: String) {
    Text(text, fontSize = 13.sp, color = BrandTextPrimary, modifier = Modifier.widthIn(max = 280.dp))
}

@Composable
private fun MessageActionIcons(copyText: String?, onShowMessage: (String) -> Unit) {
    val clipboardManager = LocalClipboardManager.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionIcon(Icons.Outlined.ThumbUp, "Suka") { onShowMessage("Mekasih masukane, Cuk!") }
        ActionIcon(Icons.Outlined.ThumbDown, "Kurang suka") { onShowMessage("Siap, tak catet masukane.") }
        ActionIcon(Icons.Outlined.ContentCopy, "Salin") {
            if (copyText != null) {
                clipboardManager.setText(AnnotatedString(copyText))
                onShowMessage("Wis dicopy, Cuk!")
            } else {
                onShowMessage("Durung isok dicopy sing iki, Cuk.")
            }
        }
        ActionIcon(Icons.Outlined.Share, "Bagikan") { onShowMessage("Fitur share durung aktif, Cuk.") }
    }
}

@Composable
private fun ActionIcon(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
        Icon(icon, contentDescription = contentDescription, tint = BrandTextSecondary, modifier = Modifier.size(15.dp))
    }
}
