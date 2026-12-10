package dev.veroanggra.jancukapp.demo

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Stage-demo safety switch. A conference Wi-Fi or an emulator's AICore
 * eligibility is outside the presenter's control, so Demo Mode routes the
 * rehearsed talk-track through [DemoScript]'s canned, zero-network replies
 * instead of risking a timeout mid-sentence. Toggled via a long press on
 * the home screen's menu icon (deliberately undiscoverable to an audience);
 * [HybridAgentRepositoryImpl] checks [enabled] before touching either real
 * agent path.
 */
object DemoModeController {
    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun toggle(): Boolean = _enabled.updateAndGetValue { !it }

    private fun MutableStateFlow<Boolean>.updateAndGetValue(transform: (Boolean) -> Boolean): Boolean {
        var result = false
        update { result = transform(it); result }
        return result
    }
}
