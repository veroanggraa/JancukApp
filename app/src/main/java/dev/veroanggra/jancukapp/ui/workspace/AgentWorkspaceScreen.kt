package dev.veroanggra.jancukapp.ui.workspace

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import dev.veroanggra.jancukapp.ui.home.AvatarBadge
import dev.veroanggra.jancukapp.ui.theme.BrandSurfaceIconCircle
import dev.veroanggra.jancukapp.ui.theme.BrandTextPrimary
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AgentWorkspaceScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialInputText: String = "",
    sessionKey: Long = 0L
) {
    val viewModel: ChatViewModel = koinViewModel(key = sessionKey.toString()) {
        parametersOf(initialInputText)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val hasConversation = uiState.messages.any { it is ChatMessage.UserText }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.onImagePicked(uri) }

    var showQrScanner by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) listState.animateScrollToItem(uiState.messages.lastIndex)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.White,
            topBar = { ChatHeader(onBack = onBack) },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                if (hasConversation) {
                    A2UISurface(
                        messages = uiState.messages,
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onSendQuickPrompt = viewModel::sendQuickPrompt,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        listState = listState
                    )
                } else {
                    FisuEmptyState(modifier = Modifier.weight(1f).fillMaxWidth())
                }
                ChatInputBar(
                    value = uiState.inputText,
                    onValueChange = viewModel::onInputTextChange,
                    hasImageAttached = uiState.pickedImageUri != null,
                    isSending = uiState.isSending,
                    onPickImage = {
                        pickImageLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearImage = viewModel::onClearImage,
                    onScanQr = { showQrScanner = true },
                    onSend = { viewModel.sendMessage(context) }
                )
            }
        }
        if (showQrScanner) {
            QrScannerScreen(
                onUrlScanned = { url ->
                    showQrScanner = false
                    viewModel.onFormUrlScanned(url)
                },
                onDismiss = { showQrScanner = false }
            )
        }
    }
}

@Composable
private fun ChatHeader(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(BrandSurfaceIconCircle, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.Menu, contentDescription = "Kembali ke Home", tint = BrandTextPrimary)
            }
        }
        Text(text = "Obrolan Baru", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = BrandTextPrimary)
        AvatarBadge(size = 38.dp)
    }
}

@Composable
private fun FisuEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = "file:///android_asset/illustrations/fisu_mascot.svg",
            contentDescription = "Maskot J.A.N.C.U.K.",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(width = 200.dp, height = 258.dp)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(text = "Hai, aku J.A.N.C.U.K.", fontSize = 18.sp, color = BrandTextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Isok Tak Bantu Opo?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = BrandTextPrimary
        )
    }
}
