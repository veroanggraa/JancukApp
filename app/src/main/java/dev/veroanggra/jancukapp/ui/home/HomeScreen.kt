package dev.veroanggra.jancukapp.ui.home

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.veroanggra.jancukapp.demo.DemoModeController
import dev.veroanggra.jancukapp.ui.theme.AssistantCardGradientBrush
import dev.veroanggra.jancukapp.ui.theme.AvatarGradientBrush
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceIconCircle
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceInputGray
import dev.veroanggra.jancukapp.ui.theme.BrandTextMuted
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import dev.veroanggra.jancukapp.ui.theme.BrandTextSecondary
import dev.veroanggra.jancukapp.ui.theme.CtaGradientBrush

private data class RecentQuery(val text: String)

private val recentQueries = listOf(
    RecentQuery("Ojol/taksi dari Stasiun Gubeng ke venue DevFest piro, Cuk?"),
    RecentQuery("Tulung rangkum poin penting slide AICore & A2UI iki.")
)

/**
 * The app's entry screen, styled after the Figma "Home Screen" exploration:
 * greeting header, assistant shortcut cards, recent queries and a CTA that
 * all funnel into the chat screen via [onStartChat].
 */
@Composable
fun HomeScreen(
    onStartChat: (prefill: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        HomeHeader()
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "Piye Rek,",
            fontSize = 27.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 34.sp,
            color = BrandTextPrimary
        )
        Text(
            text = "Isok Tak Bantu Opo?",
            fontSize = 27.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 34.sp,
            color = BrandTextPrimary
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TalkToAssistantCard(
                modifier = Modifier.weight(1f),
                onClick = { onStartChat("") }
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShortcutCard(
                    title = "Cek Ongkos",
                    subtitle = "Bandingke Ojol & Taksi",
                    icon = Icons.Outlined.DirectionsCar,
                    onClick = { onStartChat("Ojol/taksi dari Stasiun Gubeng ke venue DevFest piro, Cuk?") }
                )
                ShortcutCard(
                    title = "Catat Slide",
                    subtitle = "Rangkum Foto Materi",
                    icon = Icons.Outlined.PhotoCamera,
                    onClick = { onStartChat("Tulung catet poin pentinge slide iki, Cuk!") }
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "Riwayat Obrolan",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = BrandTextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))
        recentQueries.forEach { query ->
            RecentQueryRow(
                text = query.text,
                onClick = { onStartChat(query.text) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        StartNewChatCta(onClick = { onStartChat("") })
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HomeHeader(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val demoModeOn by DemoModeController.enabled.collectAsState()
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AvatarBadge(size = 44.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Hai, Cak/Ning", fontSize = 12.5.sp, color = BrandTextMuted)
            Text(
                text = "Selamat Datang",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                color = BrandTextPrimary
            )
        }
        IconButton(onClick = { }) {
            Icon(Icons.Outlined.Notifications, contentDescription = "Notifikasi", tint = BrandTextPrimary)
        }
        // Long press is deliberately the only way in: a stage demo's safety
        // switch shouldn't be one accidental tap away for the audience.
        IconCircleButton(
            icon = Icons.Outlined.Menu,
            contentDescription = "Menu",
            tint = if (demoModeOn) BrandDemoModeTint else BrandTextPrimary,
            onClick = { },
            onLongClick = {
                val nowOn = DemoModeController.toggle()
                val message = if (nowOn) "Demo Mode: ON" else "Demo Mode: OFF"
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        )
    }
}

private val BrandDemoModeTint = Color(0xFF8C4FFF)

@Composable
internal fun AvatarBadge(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(AvatarGradientBrush),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = "Profil",
            tint = Color.White,
            modifier = Modifier.size(size / 2)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IconCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BrandTextPrimary,
    onLongClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(BrandSurfaceIconCircle)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun TalkToAssistantCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(288.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AssistantCardGradientBrush)
            .padding(14.dp)
    ) {
        Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = BrandTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Ngobrol karo\nAsisten AI",
            fontSize = 16.5.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Medium,
            color = BrandTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Yuk, cubo saiki", fontSize = 12.5.sp, color = BrandTextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier
                .heightIn(min = 40.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CtaGradientBrush)
        ) {
            Text(
                text = "Mulai Ngobrol",
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(137.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AssistantCardGradientBrush)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(icon, contentDescription = null, tint = BrandTextPrimary, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, fontSize = 15.5.sp, fontWeight = FontWeight.Medium, color = BrandTextPrimary)
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = BrandTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = BrandTextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun RecentQueryRow(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BrandSurfaceInputGray)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarBadge(size = 34.dp)
        Text(
            text = text,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = BrandTextSecondary,
            maxLines = 2
        )
    }
}

@Composable
private fun StartNewChatCta(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(CtaGradientBrush)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Mulai Obrolan Anyar", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = Color.White)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Mulai obrolan anyar",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
