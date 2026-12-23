package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.StringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.games.onlysex.ui.game.KeepScreenAwake

internal enum class Signal(val label: StringResource, val message: StringResource, val glyph: SignalGlyph, val color: Long, val tint: Long) {
    LIKE(Res.string.signals_044, Res.string.signals_045, SignalGlyph.HEART, 0xFF1B3631, 0xFF83D9BD),
    CONTINUE(Res.string.signals_046, Res.string.signals_047, SignalGlyph.CHECK, 0xFF1B3631, 0xFF83D9BD),
    SLOWER(Res.string.signals_048, Res.string.signals_049, SignalGlyph.DOWN, 0xFF253340, 0xFF9DC5E7),
    FASTER(Res.string.signals_050, Res.string.signals_051, SignalGlyph.UP, 0xFF253340, 0xFF9DC5E7),
    CHANGE(Res.string.signals_052, Res.string.signals_053, SignalGlyph.CHANGE, 0xFF342E25, 0xFFE5BB79),
    TALK(Res.string.signals_054, Res.string.signals_055, SignalGlyph.TALK, 0xFF342E25, 0xFFE5BB79),
    PAUSE(Res.string.signals_056, Res.string.signals_057, SignalGlyph.PAUSE, 0xFF352932, 0xFFE6A2BA),
    STOP(Res.string.signals_058, Res.string.signals_058, SignalGlyph.STOP, 0xFF872B3D, 0xFFFFFFFF)
}

internal class DuringSession(private val controls: SignalControls) {
    var selected by mutableStateOf<Signal?>(null)
        private set
    val keepAwake get() = controls.settings.awake && selected != Signal.STOP
    val dim get() = controls.settings.dim && controls.dimSupported && selected != Signal.STOP

    fun send(item: Signal, message: String) {
        if (selected == Signal.STOP) return
        selected = item
        controls.send(message, when (item) {
            Signal.PAUSE -> SignalFeedback.PAUSE
            Signal.STOP -> SignalFeedback.STOP
            else -> SignalFeedback.NORMAL
        })
    }

    fun resume() {
        if (selected == Signal.STOP) return
        controls.stopVoice()
        selected = null
    }

    fun finish(onFinish: () -> Unit) {
        controls.stopVoice()
        onFinish()
    }
}

@Composable
internal fun DuringScreen(controls: SignalControls, onFinish: () -> Unit) {
    val session = remember(controls) { DuringSession(controls) }
    val signal = session.selected
    if (session.keepAwake) KeepScreenAwake()
    SignalBrightness(session.dim)
    DisposableEffect(controls) { onDispose { controls.stopVoice() } }
    fun send(item: Signal) {
        session.send(item, item.name)
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF101719)).safeDrawingPadding()) {
    val wide = maxWidth > maxHeight && maxWidth >= 600.dp
    val cardHeight = 112.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    Column(
        Modifier.fillMaxSize().padding(if (wide) 12.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (signal != null) {
            Surface(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                color = Color(signal.color), shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
                    SignalIcon(signal.glyph, Color(signal.tint), Modifier.size(64.dp))
                    Text(stringResource(signal.message), color = Color(signal.tint), fontSize = 32.sp, lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, softWrap = true)
                    if (signal == Signal.STOP) Text(stringResource(Res.string.signals_059), color = Color.White, textAlign = TextAlign.Center)
                    if (signal == Signal.PAUSE) Text(stringResource(Res.string.signals_060), color = Color.White, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (signal != Signal.STOP) {
                SignalActionButton(stringResource(Res.string.signals_061), SignalGlyph.BACK, Color(0xFF352932), Color(0xFFE6A2BA)) { session.resume() }
                Spacer(Modifier.height(10.dp))
                SignalButton(Signal.STOP, Modifier.fillMaxWidth()) { send(Signal.STOP) }
            } else {
                SignalActionButton(stringResource(Res.string.signals_043), SignalGlyph.CHECK, Color(0xFF352932), Color(0xFFE6A2BA)) { session.finish(onFinish) }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { session.finish(onFinish) }) {
                    SignalIcon(SignalGlyph.BACK, Color(0xFFE6A2BA), Modifier.size(20.dp))
                    Text(stringResource(Res.string.signals_064), color = Color(0xFFE6A2BA))
                }
            }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (wide) 8.dp else 12.dp)) {
                if (!wide) SignalIcon(SignalGlyph.PULSE, Color(0xFFE6A2BA), Modifier.size(48.dp))
                Text(stringResource(Res.string.signals_title), color = Color(0xFFE7F7F3), fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(stringResource(Res.string.signals_108), color = Color(0xFFE6A2BA), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(Res.string.signals_062), color = Color(0xFF91B4AD), textAlign = TextAlign.Center)
                Column(Modifier.widthIn(max = if (wide) 760.dp else 480.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Signal.entries.take(6).chunked(if (wide) 3 else 2).forEach { pair ->
                        Row(Modifier.fillMaxWidth().height(cardHeight), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { item -> SignalButton(item, Modifier.weight(1f).fillMaxHeight()) { send(item) } }
                        }
                    }
                    SignalButton(Signal.PAUSE, Modifier.fillMaxWidth()) { send(Signal.PAUSE) }
                }
                Text(stringResource(Res.string.signals_063), color = Color(0xFF91B4AD), fontSize = 12.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(8.dp))
            SignalButton(Signal.STOP, Modifier.widthIn(max = if (wide) 760.dp else 480.dp).fillMaxWidth()) { send(Signal.STOP) }
        }
    }
    }
}

@Composable
private fun SignalButton(signal: Signal, modifier: Modifier, onClick: () -> Unit) {
    if (signal == Signal.STOP || signal == Signal.PAUSE) {
        SignalActionButton(stringResource(signal.label), signal.glyph, Color(signal.color), Color(signal.tint), modifier, onClick)
        return
    }
    Surface(onClick = onClick, modifier = modifier.heightIn(min = 56.dp),
        color = Color(signal.color), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
            SignalIcon(signal.glyph, Color(signal.tint), Modifier.size(32.dp))
            Text(stringResource(signal.label), color = Color(signal.tint), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SignalActionButton(label: String, glyph: SignalGlyph, background: Color, tint: Color,
    modifier: Modifier = Modifier.fillMaxWidth(), onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.heightIn(min = 60.dp), color = background,
        shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            SignalIcon(glyph, tint, Modifier.size(24.dp))
            Text(label, color = tint, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}
