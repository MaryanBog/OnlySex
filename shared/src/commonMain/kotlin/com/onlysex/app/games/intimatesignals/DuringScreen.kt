package com.onlysex.app.games.intimatesignals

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

private enum class Signal(val label: String, val message: String, val glyph: SignalGlyph, val color: Long) {
    LIKE("I love this", "I LOVE THIS", SignalGlyph.HEART, 0xFF225E4D),
    CONTINUE("Keep going", "KEEP GOING", SignalGlyph.CHECK, 0xFF225E4D),
    SLOWER("Slower", "SLOWER", SignalGlyph.DOWN, 0xFF30465D),
    FASTER("Faster", "FASTER", SignalGlyph.UP, 0xFF30465D),
    CHANGE("Let's change", "LET'S CHANGE", SignalGlyph.CHANGE, 0xFF66522E),
    TALK("Talk to me", "TALK TO ME", SignalGlyph.TALK, 0xFF66522E),
    PAUSE("I need a moment", "I NEED A MOMENT", SignalGlyph.PAUSE, 0xFF42343A),
    STOP("STOP", "STOP", SignalGlyph.STOP, 0xFFA32C40)
}

@Composable
internal fun DuringScreen(controls: SignalControls, onFinish: () -> Unit) {
    var selected by remember { mutableStateOf<Signal?>(null) }
    val signal = selected
    if (controls.settings.awake && signal != Signal.STOP) KeepScreenAwake()
    SignalBrightness(controls.settings.dim && signal != Signal.STOP)
    DisposableEffect(controls) { onDispose { controls.stopVoice() } }
    fun send(item: Signal) {
        selected = item
        controls.send(item.label)
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFF101719)).safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (signal != null) {
            Surface(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                color = Color(signal.color), shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
                    SignalIcon(signal.glyph, Color.White, Modifier.size(64.dp))
                    Text(signal.message, color = Color.White, fontSize = 36.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    if (signal == Signal.STOP) Text("Session ended. Stop and respect your partner's request.", color = Color.White, textAlign = TextAlign.Center)
                    if (signal == Signal.PAUSE) Text("Pause and check in with each other.", color = Color.White, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (signal != Signal.STOP) {
                Button(onClick = { controls.stopVoice(); selected = null }, modifier = Modifier.fillMaxWidth()) { Text("Return to signals") }
                SignalButton(Signal.STOP, Modifier.fillMaxWidth()) { send(Signal.STOP) }
            } else {
                Button(onClick = { selected = null; onFinish() }, modifier = Modifier.fillMaxWidth()) { Text("Finish") }
            }
        } else {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("INTIMATE SIGNALS", color = Color(0xFF5EEAD4), fontWeight = FontWeight.Bold)
                Text("Share how you feel", color = Color(0xFFE7F7F3), fontSize = 24.sp)
                Text("Either partner can send a signal. Check in with each other; a signal is not consent.", color = Color(0xFFA8BDB8))
                Signal.entries.take(6).chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { item -> SignalButton(item, Modifier.weight(1f).heightIn(min = 100.dp)) { send(item) } }
                    }
                }
                SignalButton(Signal.PAUSE, Modifier.fillMaxWidth()) { send(Signal.PAUSE) }
            }
            Spacer(Modifier.height(8.dp))
            SignalButton(Signal.STOP, Modifier.fillMaxWidth()) { send(Signal.STOP) }
            TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Back", color = Color(0xFF5EEAD4)) }
        }
    }
}

@Composable
private fun SignalButton(signal: Signal, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.heightIn(min = 56.dp),
        color = Color(signal.color), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
            SignalIcon(signal.glyph, Color.White, Modifier.size(if (signal == Signal.STOP) 20.dp else 32.dp))
            Text(signal.label, color = Color.White, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}
