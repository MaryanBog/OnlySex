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
    val spoken = Signal.entries.map { stringResource(it.label) }
    fun send(item: Signal) {
        session.send(item, spoken[item.ordinal])
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF101719)).safeDrawingPadding()) {
    val wide = maxWidth > maxHeight && maxWidth >= 600.dp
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
                Button(onClick = { session.resume() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6A2BA), contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_061)) }
                SignalButton(Signal.STOP, Modifier.fillMaxWidth()) { send(Signal.STOP) }
            } else {
                Button(onClick = { session.finish(onFinish) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6A2BA), contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_043)) }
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
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { item -> SignalButton(item, Modifier.weight(1f).heightIn(min = if (wide) 64.dp else 88.dp)) { send(item) } }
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
    Surface(onClick = onClick, modifier = modifier.heightIn(min = 56.dp),
        color = Color(signal.color), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
            SignalIcon(signal.glyph, Color(signal.tint), Modifier.size(if (signal == Signal.STOP || signal == Signal.PAUSE) 24.dp else 32.dp))
            Text(stringResource(signal.label), color = Color(signal.tint), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}
