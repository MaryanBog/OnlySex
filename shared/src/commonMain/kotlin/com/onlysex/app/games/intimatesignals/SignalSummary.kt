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
internal fun SignalResultCard(accent: Color, advice: List<StringResource>) {
    Surface(color = Color(0xFF1C292B), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            advice.forEach { item ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    SignalIcon(SignalGlyph.TALK, accent, Modifier.size(22.dp))
                    Text(stringResource(item), color = Color(0xFFE7F7F3), modifier = Modifier.weight(1f))
                }
            }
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

@Composable
internal fun AfterResultCard(advice: List<StringResource>) {
    val future = setOf(Res.string.signals_result_kind, Res.string.signals_result_communicate,
        Res.string.signals_result_moretime, Res.string.signals_result_variety,
        Res.string.signals_result_spontaneous, Res.string.signals_result_feedback,
        Res.string.signals_result_maintain, Res.string.signals_result_next_discuss,
        Res.string.signals_result_after_different, Res.string.signals_result_after_missing)
    val next = advice.filter { it in future }
    val reflection = advice.filterNot { it in future }
    if (reflection.isNotEmpty()) {
        Text(stringResource(Res.string.signals_after_result_reflection), color = Color(0xFF5EEAD4), fontWeight = FontWeight.Bold)
        SignalResultCard(Color(0xFF5EEAD4), reflection)
    }
    if (next.isNotEmpty()) {
        Text(stringResource(Res.string.signals_after_result_next), color = Color(0xFF5EEAD4), fontWeight = FontWeight.Bold)
        SignalResultCard(Color(0xFF5EEAD4), next)
    }
}
