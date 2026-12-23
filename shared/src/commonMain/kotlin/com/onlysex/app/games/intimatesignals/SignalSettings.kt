package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.StringResource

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
    SettingRow(stringResource(Res.string.signals_095), if (controls.voiceReady) stringResource(Res.string.signals_096) else stringResource(Res.string.signals_097), s.voice && controls.voiceReady, controls.voiceReady) { controls.update(s.copy(voice = it)) }
    SettingRow(stringResource(Res.string.signals_098), stringResource(Res.string.signals_099), s.vibration, controls.vibrationSupported) { controls.update(s.copy(vibration = it)) }
    SettingRow(stringResource(Res.string.signals_100), stringResource(Res.string.signals_101), s.awake, true) { controls.update(s.copy(awake = it)) }
    SettingRow(stringResource(Res.string.signals_102), stringResource(Res.string.signals_103), s.dim && controls.dimSupported, controls.dimSupported) { controls.update(s.copy(dim = it)) }
    Text(stringResource(Res.string.signals_104), color = Color(0xFF91B4AD))
}

@Composable private fun SettingRow(title: String, description: String, checked: Boolean, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color(0xFFE7F7F3))
            Text(description, color = Color(0xFF91B4AD))
        }
        Switch(checked = checked, onCheckedChange = change, enabled = enabled, colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF101719), checkedTrackColor = Color(0xFF5EEAD4), uncheckedThumbColor = Color(0xFFA8BDB8), uncheckedTrackColor = Color(0xFF263634), uncheckedBorderColor = Color(0xFF91B4AD)))
    }
}
