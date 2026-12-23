package com.onlysex.app.games.intimatesignals

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal data class SignalSettings(val voice: Boolean = false, val vibration: Boolean = false, val awake: Boolean = true, val dim: Boolean = true)

internal class SignalControls(initial: SignalSettings, private val save: (SignalSettings) -> Unit,
    private val speak: (String) -> Unit, private val vibrate: () -> Unit, val stopVoice: () -> Unit,
    val voiceSupported: Boolean = true, val vibrationSupported: Boolean = true, val dimSupported: Boolean = true) {
    var settings by mutableStateOf(initial)
        private set
    var voiceReady by mutableStateOf(false)
    fun update(value: SignalSettings) { settings = value; save(value); if (!value.voice) stopVoice() }
    fun send(message: String) {
        stopVoice()
        if (settings.voice && voiceReady) speak(message)
        if (settings.vibration && vibrationSupported) vibrate()
    }
}

@Composable internal expect fun rememberSignalControls(): SignalControls
@Composable internal expect fun SignalBrightness(enabled: Boolean)

@Composable internal fun SignalSettingsScreen(controls: SignalControls) {
    val s = controls.settings
    SettingRow("Voice signals", if (controls.voiceReady) "Speak selected messages offline" else "Offline voice unavailable or initializing", s.voice && controls.voiceReady, controls.voiceReady) { controls.update(s.copy(voice = it)) }
    SettingRow("Vibration", "Vibrate when sending a signal", s.vibration, controls.vibrationSupported) { controls.update(s.copy(vibration = it)) }
    SettingRow("Keep screen awake", "During active sessions", s.awake, true) { controls.update(s.copy(awake = it)) }
    SettingRow("Dim screen", "Reduce brightness during active sessions", s.dim && controls.dimSupported, controls.dimSupported) { controls.update(s.copy(dim = it)) }
    Text("Privacy · Only technical settings are saved. Your intimate answers are never saved.", color = Color(0xFF91B4AD))
}

@Composable private fun SettingRow(title: String, description: String, checked: Boolean, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color(0xFFE7F7F3))
            Text(description, color = Color(0xFF91B4AD))
        }
        Switch(checked = checked, onCheckedChange = change, enabled = enabled)
    }
}
