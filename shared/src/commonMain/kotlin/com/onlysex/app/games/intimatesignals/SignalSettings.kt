package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.StringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal data class SignalSettings(val voice: Boolean = true, val vibration: Boolean = true, val awake: Boolean = true, val dim: Boolean = true)

internal fun readSignalSettings(read: (String, Boolean) -> Boolean) = SignalSettings(
    read("voice", true), read("vibration", true), read("awake", true), read("dim", true)
)

internal fun writeSignalSettings(settings: SignalSettings, write: (String, Boolean) -> Unit) {
    write("voice", settings.voice)
    write("vibration", settings.vibration)
    write("awake", settings.awake)
    write("dim", settings.dim)
}

internal enum class SignalFeedback { NORMAL, PAUSE, STOP }

internal class SignalControls(initial: SignalSettings, private val save: (SignalSettings) -> Unit,
    private val speak: (String) -> Unit, private val vibrate: (SignalFeedback) -> Unit, val stopVoice: () -> Unit,
    val voiceSupported: Boolean = true, val vibrationSupported: Boolean = true, val dimSupported: Boolean = true) {
    var settings by mutableStateOf(initial)
        private set
    var voiceReady by mutableStateOf(false)
    fun update(value: SignalSettings) { settings = value; save(value); if (!value.voice) stopVoice() }
    fun send(message: String, feedback: SignalFeedback = SignalFeedback.NORMAL) {
        stopVoice()
        if (settings.voice && voiceReady && voiceSupported) speak(message)
        if (settings.vibration && vibrationSupported) vibrate(feedback)
    }
}

@Composable internal expect fun rememberSignalControls(): SignalControls
@Composable internal expect fun SignalBrightness(enabled: Boolean)

@Composable internal fun SignalSettingsScreen(controls: SignalControls, wide: Boolean) {
    val s = controls.settings
    Column(Modifier.widthIn(max = if (wide) 760.dp else 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SignalIcon(SignalGlyph.SETTINGS, Color(0xFF5EEAD4), Modifier.size(24.dp))
            Text(stringResource(Res.string.signals_105), color = Color(0xFF5EEAD4), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        SettingRow(SignalGlyph.TALK, stringResource(Res.string.signals_095), if (controls.voiceReady) stringResource(Res.string.signals_096) else stringResource(Res.string.signals_097), s.voice && controls.voiceReady, controls.voiceReady) { controls.update(s.copy(voice = it)) }
        SettingRow(SignalGlyph.PULSE, stringResource(Res.string.signals_098), stringResource(Res.string.signals_099), s.vibration, controls.vibrationSupported) { controls.update(s.copy(vibration = it)) }
        SettingRow(SignalGlyph.SUN, stringResource(Res.string.signals_100), stringResource(Res.string.signals_101), s.awake, true) { controls.update(s.copy(awake = it)) }
        SettingRow(SignalGlyph.SHIELD, stringResource(Res.string.signals_102), stringResource(Res.string.signals_103), s.dim && controls.dimSupported, controls.dimSupported) { controls.update(s.copy(dim = it)) }
        Surface(color = Color(0xFF1B3433), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SignalIcon(SignalGlyph.SHIELD, Color(0xFF5EEAD4), Modifier.size(24.dp))
                Text(stringResource(Res.string.signals_104), color = Color(0xFFD1D9D7), fontSize = 14.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable private fun SettingRow(glyph: SignalGlyph, title: String, description: String, checked: Boolean, enabled: Boolean, change: (Boolean) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFF1B3433), shape = RoundedCornerShape(20.dp)) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SignalIcon(glyph, Color(0xFF5EEAD4), Modifier.size(28.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color(0xFFE7F7F3), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFFD1D9D7), fontSize = 14.sp)
        }
        Switch(checked = checked, onCheckedChange = change, enabled = enabled, colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF101719), checkedTrackColor = Color(0xFF5EEAD4), uncheckedThumbColor = Color(0xFFA8BDB8), uncheckedTrackColor = Color(0xFF263634), uncheckedBorderColor = Color(0xFF91B4AD)))
    }
}
}
