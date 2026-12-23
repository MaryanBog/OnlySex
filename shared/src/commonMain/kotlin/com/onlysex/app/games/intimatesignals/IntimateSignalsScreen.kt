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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class SignalsPage { HOME, BEFORE, DURING, AFTER, SETTINGS }
private val Background = Color(0xFF101719)
private val Accent = Color(0xFF5EEAD4)

@Composable
fun IntimateSignalsScreen(onBackToHub: () -> Unit) {
    val controls = rememberSignalControls()
    var page by remember { mutableStateOf(SignalsPage.HOME) }
    if (page == SignalsPage.DURING) {
        DuringScreen(controls) { page = SignalsPage.HOME }
        return
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (page == SignalsPage.HOME) onBackToHub() else page = SignalsPage.HOME }) {
                SignalIcon(SignalGlyph.BACK, Accent, Modifier.size(20.dp))
                Text("Back", color = Accent)
            }
            Spacer(Modifier.weight(1f))
            if (page == SignalsPage.HOME) TextButton(onClick = { page = SignalsPage.SETTINGS }) {
                SignalIcon(SignalGlyph.SETTINGS, Accent, Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Settings", color = Accent)
            }
        }
        if (page == SignalsPage.HOME) SignalIcon(SignalGlyph.HEART, Accent, Modifier.size(48.dp))
        Text("Intimate Signals", color = Color(0xFFE7F7F3), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        when (page) {
            SignalsPage.HOME -> {
                Text("Connect. Communicate. Understand.", color = Color(0xFF91B4AD))
                SectionCard(SignalGlyph.SUN, "BEFORE", "Understand each other's needs", Color(0xFF302B24), Color(0xFFE5BB79)) { page = SignalsPage.BEFORE }
                SectionCard(SignalGlyph.PULSE, "DURING", "Express how you feel", Color(0xFF32252D), Color(0xFFE6A2BA)) { page = SignalsPage.DURING }
                SectionCard(SignalGlyph.TALK, "AFTER", "Reflect and grow together", Color(0xFF1B3433), Accent) { page = SignalsPage.AFTER }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SignalIcon(SignalGlyph.SHIELD, Color(0xFF91B4AD), Modifier.size(18.dp))
                    Text("Private · Offline · No saved answers", color = Color(0xFF91B4AD), fontSize = 12.sp)
                }
            }
            SignalsPage.BEFORE -> BeforeScreen { page = SignalsPage.HOME }
            SignalsPage.DURING -> Unit
            SignalsPage.AFTER -> AfterScreen { page = SignalsPage.HOME }
            SignalsPage.SETTINGS -> SignalSettingsScreen(controls)
        }
    }
}

@Composable
private fun SectionCard(glyph: SignalGlyph, title: String, subtitle: String, background: Color, accent: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(), color = background, shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SignalIcon(glyph, accent, Modifier.size(36.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFFD1D9D7), fontSize = 14.sp)
            }
            SignalIcon(SignalGlyph.NEXT, accent, Modifier.size(24.dp))
        }
    }
}
