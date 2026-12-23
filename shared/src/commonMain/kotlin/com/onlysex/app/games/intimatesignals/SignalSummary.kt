package com.onlysex.app.games.intimatesignals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SignalSummaryCards(wide: Boolean, accent: Color, labels: List<StringResource>, glyphs: List<SignalGlyph>, limits: Boolean, values: @Composable (Int, Int) -> List<String>) {
    @Composable fun Partner(player: Int, modifier: Modifier) {
        Surface(modifier = modifier, color = Color(0xFF1C292B), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(Res.string.signals_002, player + 1), color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                for (index in labels.indices) {
                    val items = values(player, index)
                    val tint = if (limits && index == 2) Color(0xFFF1ADB9) else if (index == 1) Color(0xFFA8E2CF) else accent
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SignalIcon(glyphs[index], tint, Modifier.size(20.dp))
                        Text(stringResource(labels[index]), color = tint, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                    if (items.isEmpty()) Text(stringResource(Res.string.signals_summary_skipped), color = Color(0xFFA8BDB8), fontSize = 13.sp)
                    else items.forEach { item ->
                        Surface(color = tint.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(item, color = Color(0xFFE7F7F3), modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                    }
                }
            }
        }
    }
    if (wide) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Partner(0, Modifier.weight(1f)); Partner(1, Modifier.weight(1f))
    } else Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Partner(0, Modifier.fillMaxWidth()); Partner(1, Modifier.fillMaxWidth())
    }
}

@Composable
internal fun SignalSummaryAdvice(accent: Color, advice: StringResource) {
    Surface(color = accent.copy(alpha = 0.10f), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            SignalIcon(SignalGlyph.TALK, accent, Modifier.size(24.dp))
            Text(stringResource(advice), color = Color(0xFFE7F7F3), modifier = Modifier.weight(1f))
        }
    }
}

@Composable
internal fun SignalSummaryPrivacy(accent: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        SignalIcon(SignalGlyph.SHIELD, accent, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(Res.string.signals_094), color = Color(0xFFA8BDB8), fontSize = 13.sp)
    }
}
