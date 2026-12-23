package com.onlysex.app.games.intimatesignals

import com.onlysex.app.core.theme.ModuleCanvas
import com.onlysex.app.core.theme.ModuleCardRadius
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
import com.onlysex.app.navigation.SystemBack
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class SignalsPage { HOME, BEFORE, DURING, AFTER, SETTINGS;
    fun back(): SignalsPage = HOME
    fun open(target: SignalsPage): SignalsPage = if (this == HOME) target else this
}
private val Background = ModuleCanvas
private val Accent = Color(0xFF5EEAD4)

@Composable
fun IntimateSignalsScreen(onBackToHub: () -> Unit) {
    val controls = rememberSignalControls()
    var page by remember { mutableStateOf(SignalsPage.HOME) }
    SystemBack(true) { if (page == SignalsPage.HOME) onBackToHub() else page = page.back() }
    if (page == SignalsPage.DURING) {
        DuringScreen(controls) { page = page.back() }
        return
    }
    val pageAccent = if (page == SignalsPage.BEFORE) Color(0xFFE5BB79) else Accent
    BoxWithConstraints(Modifier.fillMaxSize().background(Background).safeDrawingPadding()) {
    val wide = maxWidth > maxHeight && maxWidth >= 600.dp
    val scroll = rememberScrollState()
    LaunchedEffect(page) { scroll.scrollTo(0) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(if (wide) 12.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (wide) 8.dp else 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (page == SignalsPage.HOME) onBackToHub() else page = page.back() }) {
                SignalIcon(SignalGlyph.BACK, pageAccent, Modifier.size(20.dp))
                Text(stringResource(Res.string.signals_064), color = pageAccent)
            }
            Spacer(Modifier.weight(1f))
            if (page == SignalsPage.HOME) TextButton(onClick = { page = page.open(SignalsPage.SETTINGS) }) {
                SignalIcon(SignalGlyph.SETTINGS, Accent, Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.signals_105), color = Accent)
            }
        }
        if (page == SignalsPage.HOME && !wide) SignalIcon(SignalGlyph.HEART, Accent, Modifier.size(48.dp))
        Text(stringResource(Res.string.signals_title), color = Color(0xFFE7F7F3), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        when (page) {
            SignalsPage.HOME -> {
                Text(stringResource(Res.string.signals_106), color = Color(0xFF91B4AD))
                SectionCard(SignalGlyph.SUN, stringResource(Res.string.signals_024), stringResource(Res.string.signals_107), Color(0xFF302B24), Color(0xFFE5BB79)) { page = page.open(SignalsPage.BEFORE) }
                SectionCard(SignalGlyph.PULSE, stringResource(Res.string.signals_108), stringResource(Res.string.signals_109), Color(0xFF32252D), Color(0xFFE6A2BA)) { page = page.open(SignalsPage.DURING) }
                SectionCard(SignalGlyph.TALK, stringResource(Res.string.signals_085), stringResource(Res.string.signals_110), Color(0xFF1B3433), Accent) { page = page.open(SignalsPage.AFTER) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SignalIcon(SignalGlyph.SHIELD, Color(0xFF91B4AD), Modifier.size(18.dp))
                    Text(stringResource(Res.string.signals_111), color = Color(0xFF91B4AD), fontSize = 12.sp)
                }
            }
            SignalsPage.BEFORE -> BeforeScreen(wide) { page = page.back() }
            SignalsPage.DURING -> Unit
            SignalsPage.AFTER -> AfterScreen(wide) { page = page.back() }
            SignalsPage.SETTINGS -> SignalSettingsScreen(controls, wide)
        }
    }
    }
}

@Composable
internal fun <T> SignalOptionRows(options: List<T>, wide: Boolean, content: @Composable (T, Modifier) -> Unit) {
    if (wide) {
        options.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { option -> content(option, Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    } else {
        options.forEach { option -> content(option, Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun SectionCard(glyph: SignalGlyph, title: String, subtitle: String, background: Color, accent: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(), color = background, shape = RoundedCornerShape(ModuleCardRadius)) {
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
