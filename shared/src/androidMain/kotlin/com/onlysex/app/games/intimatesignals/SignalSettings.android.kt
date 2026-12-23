package com.onlysex.app.games.intimatesignals

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.media.MediaPlayer
import android.media.AudioAttributes
import com.onlysex.app.shared.R
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.annotation.SuppressLint
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.onlysex.app.core.localization.LocalAppLanguage

@Composable internal actual fun rememberSignalControls(): SignalControls {
    val context = LocalContext.current.applicationContext
    val language = LocalAppLanguage.current.code
    val prefs = remember(context) { context.getSharedPreferences("intimate_signals_settings", Context.MODE_PRIVATE) }
    val player = remember(context) { EmbeddedSignalPlayer(context) }
    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
    val controls = remember(prefs, vibrator, language, player) {
        SignalControls(readSignalSettings { key, fallback -> prefs.getBoolean(key, fallback) },
            { s -> val editor = prefs.edit(); writeSignalSettings(s) { key, value -> editor.putBoolean(key, value) }; editor.apply() },
            { message -> player.play(language, message) },
            { feedback -> playSignalVibration(vibrator, feedback) }, { player.stop() },
            vibrationSupported = vibrator?.hasVibrator() == true)
    }
    DisposableEffect(controls) {
        controls.voiceReady = true
        onDispose { controls.voiceReady = false; player.stop() }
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

private class EmbeddedSignalPlayer(private val context: Context) {
    private var active: MediaPlayer? = null

    fun stop() {
        val previous = active
        active = null
        previous?.release()
    }

    fun play(language: String, key: String) {
        stop()
        val id = when (key) {
            "LIKE" -> if (language == "ru") R.raw.signal_ru_like else R.raw.signal_en_like
            "CONTINUE" -> if (language == "ru") R.raw.signal_ru_continue else R.raw.signal_en_continue
            "SLOWER" -> if (language == "ru") R.raw.signal_ru_slower else R.raw.signal_en_slower
            "FASTER" -> if (language == "ru") R.raw.signal_ru_faster else R.raw.signal_en_faster
            "CHANGE" -> if (language == "ru") R.raw.signal_ru_change else R.raw.signal_en_change
            "TALK" -> if (language == "ru") R.raw.signal_ru_talk else R.raw.signal_en_talk
            "PAUSE" -> if (language == "ru") R.raw.signal_ru_pause else R.raw.signal_en_pause
            "STOP" -> if (language == "ru") R.raw.signal_ru_stop else R.raw.signal_en_stop
            else -> return
        }
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val next = runCatching { MediaPlayer.create(context, id, attributes, 0) }.getOrNull() ?: return
        active = next
        next.setOnCompletionListener { if (active === it) stop() }
        next.setOnErrorListener { media, _, _ -> if (active === media) stop(); true }
        try { next.start() } catch (_: IllegalStateException) { stop() }
    }
}
