package com.onlysex.app.games.intimatesignals

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.speech.tts.TextToSpeech
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.annotation.SuppressLint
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
    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
    val controls = remember(prefs, view, vibrator) {
        SignalControls(readSignalSettings { key, fallback -> prefs.getBoolean(key, fallback) },
            { s -> val editor = prefs.edit(); writeSignalSettings(s) { key, value -> editor.putBoolean(key, value) }; editor.apply() },
            { message -> engine?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "signal") },
            { feedback -> playSignalVibration(vibrator, feedback) }, { engine?.stop() },
            vibrationSupported = vibrator?.hasVibrator() == true)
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

@SuppressLint("MissingPermission")
private fun playSignalVibration(vibrator: Vibrator?, feedback: SignalFeedback) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    val pattern = when (feedback) {
        SignalFeedback.NORMAL -> longArrayOf(0, 100)
        SignalFeedback.PAUSE -> longArrayOf(0, 150, 100, 150)
        SignalFeedback.STOP -> longArrayOf(0, 350, 100, 350)
    }
    vibrator.cancel()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(pattern, -1)
    }
}
