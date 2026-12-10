package dev.veroanggra.jancukapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.veroanggra.jancukapp.ui.home.HomeScreen
import dev.veroanggra.jancukapp.ui.workspace.AgentWorkspaceScreen

private sealed interface JancukScreen {
    data object Home : JancukScreen
    data object Chat : JancukScreen
}

/**
 * Switches between the Home screen and the chat/agent workspace, mirroring
 * the three-screen flow (Home -> New Chat -> Conversation) from the Figma
 * design while reusing the existing agent/A2UI pipeline underneath.
 */
@Composable
fun JancukApp(modifier: Modifier = Modifier) {
    var screen by remember { mutableStateOf<JancukScreen>(JancukScreen.Home) }
    var chatPrefill by rememberSaveable { mutableStateOf("") }
    // A fresh key per "New Chat" so koinViewModel() hands out a fresh
    // ChatViewModel (and therefore a fresh Gemini chat session) each time,
    // instead of resuming the Activity-scoped instance from last time.
    var chatSessionKey by rememberSaveable { mutableStateOf(0L) }

    when (screen) {
        JancukScreen.Home -> HomeScreen(
            modifier = modifier,
            onStartChat = { prefill ->
                chatPrefill = prefill
                chatSessionKey = System.nanoTime()
                screen = JancukScreen.Chat
            }
        )

        JancukScreen.Chat -> AgentWorkspaceScreen(
            modifier = modifier,
            initialInputText = chatPrefill,
            sessionKey = chatSessionKey,
            onBack = { screen = JancukScreen.Home }
        )
    }
}
