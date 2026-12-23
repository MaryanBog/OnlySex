package com.onlysex.app.games.intimatesignals

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.speech.tts.TextToSpeech
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.onlysex.app.core.localization.LocalAppLanguage

@Composable internal actual fun rememberSignalControls(): SignalControls {
    val context = LocalContext.current.applicationContext
    val view = LocalView.current
    val language = LocalAppLanguage.current.code
    val prefs = remember(context) { context.getSharedPreferences("intimate_signals_settings", Context.MODE_PRIVATE) }
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    val controls = remember(prefs, view) {
        SignalControls(SignalSettings(prefs.getBoolean("voice", false), prefs.getBoolean("vibration", false), prefs.getBoolean("awake", true), prefs.getBoolean("dim", true)),
            { s -> prefs.edit().putBoolean("voice", s.voice).putBoolean("vibration", s.vibration).putBoolean("awake", s.awake).putBoolean("dim", s.dim).apply() },
            { message -> engine?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "signal") },
            { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS) }, { engine?.stop() })
    }
    DisposableEffect(context, controls, language) {
        var disposed = false
        val tts = TextToSpeech(context) { status ->
            view.post {
                if (!disposed && status == TextToSpeech.SUCCESS) {
                    val current = engine
                    val offline = current?.voices?.firstOrNull { it.locale.language == language && !it.isNetworkConnectionRequired && "notInstalled" !in it.features }
                    controls.voiceReady = offline != null && current?.setVoice(offline) == TextToSpeech.SUCCESS
                }
            }
        }
        engine = tts
        onDispose { disposed = true; controls.voiceReady = false; tts.stop(); tts.shutdown(); engine = null }
    }
    return controls
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

@Composable internal actual fun SignalBrightness(enabled: Boolean) {
    val window = LocalContext.current.activity()?.window
    DisposableEffect(window, enabled) {
        val previous = window?.attributes?.screenBrightness
        if (enabled && window != null) window.attributes = window.attributes.apply { screenBrightness = 0.25f }
        onDispose { if (enabled && window != null && previous != null) window.attributes = window.attributes.apply { screenBrightness = previous } }
    }
}
