package com.onlysex.app.games.intimatesignals

import androidx.compose.runtime.*
import platform.Foundation.NSUserDefaults
import platform.AudioToolbox.AudioServicesPlaySystemSound
import platform.AudioToolbox.kSystemSoundID_Vibrate

@Composable internal actual fun rememberSignalControls(): SignalControls = remember {
    val prefs = NSUserDefaults.standardUserDefaults
    fun read(key: String, fallback: Boolean): Boolean = if (prefs.objectForKey(key) == null) fallback else prefs.boolForKey(key)
    SignalControls(SignalSettings(false, read("signals.vibration", false), read("signals.awake", true), false),
        { s -> prefs.setBool(s.vibration, forKey = "signals.vibration"); prefs.setBool(s.awake, forKey = "signals.awake") },
        {}, { AudioServicesPlaySystemSound(kSystemSoundID_Vibrate) }, {}, voiceSupported = false, dimSupported = false)
}

@Composable internal actual fun SignalBrightness(enabled: Boolean) = Unit
