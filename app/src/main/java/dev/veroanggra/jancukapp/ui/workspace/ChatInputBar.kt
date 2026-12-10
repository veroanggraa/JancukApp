package dev.veroanggra.jancukapp.ui.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceInputGray
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import dev.veroanggra.jancukapp.ui.theme.BrandTextSecondary

@Composable
fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    hasImageAttached: Boolean,
    isSending: Boolean,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    onScanQr: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        if (hasImageAttached) {
            AssistChip(
                onClick = onClearImage,
                label = { Text("Foto terlampir • hapus") },
                trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = AssistChipDefaults.assistChipColors(containerColor = BrandSurfaceInputGray)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(BrandSurfaceInputGray)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontSize = 13.5.sp, color = BrandTextPrimary),
                maxLines = 4,
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text("Takon opo wae, Cuk...", fontSize = 13.5.sp, color = BrandTextSecondary)
                    }
                    innerTextField()
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPickImage, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Outlined.Add, contentDescription = "Lampirkan foto", tint = BrandTextPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(onClick = onScanQr, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Scan QR form feedback", tint = BrandTextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
                if (isSending) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BrandTextPrimary)
                } else if (value.isNotBlank() || hasImageAttached) {
                    IconButton(onClick = onSend, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Kirim", tint = BrandTextPrimary, modifier = Modifier.size(18.dp))
                    }
                } else {
                    IconButton(onClick = { }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Outlined.Mic, contentDescription = "Rekam suara", tint = BrandTextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
