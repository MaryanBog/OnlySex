package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.StringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class BeforeQuestion(val title: StringResource, val options: List<StringResource>, val exclusive: StringResource? = null)
private val questions = listOf(
    BeforeQuestion(Res.string.signals_003, listOf(Res.string.signals_004, Res.string.signals_005, Res.string.signals_006, Res.string.signals_007, Res.string.signals_008, Res.string.signals_009)),
    BeforeQuestion(Res.string.signals_010, listOf(Res.string.signals_011, Res.string.signals_012, Res.string.signals_013, Res.string.signals_014, Res.string.signals_015, Res.string.signals_016)),
    BeforeQuestion(Res.string.signals_017, listOf(Res.string.signals_018, Res.string.signals_019, Res.string.signals_020, Res.string.signals_021, Res.string.signals_022, Res.string.signals_023), exclusive = Res.string.signals_023)
)
private val Gold = Color(0xFFE5BB79)
private val Light = Color(0xFFE7F7F3)
private val Muted = Color(0xFFA8BDB8)

@Composable
internal fun BeforeScreen(wide: Boolean, onFinish: () -> Unit) {
    var session by remember { mutableStateOf(SignalSession()) }
    val step = session.step
    val choices = session.choices
    Column(Modifier.widthIn(max = if (wide) 760.dp else 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(Res.string.signals_024), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (!session.started) {
            Text(stringResource(Res.string.signals_intro_title), color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(Res.string.signals_031), color = Muted)
            Button(onClick = { session = session.start() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_034)) }
        } else if (session.handover) {
            Text(if (step == 3) stringResource(Res.string.signals_025) else stringResource(Res.string.signals_026), color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (step == 3) stringResource(Res.string.signals_027) else stringResource(Res.string.signals_028), color = Muted)
            Button(onClick = { session = session.confirm() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(if (step == 3) stringResource(Res.string.signals_029) else stringResource(Res.string.signals_030)) }
        } else if (step < 6) {
            val q = questions[step % 3]
            Text(stringResource(Res.string.signals_001, step / 3 + 1, step % 3 + 1), color = Muted)
            LinearProgressIndicator(progress = { (step % 3 + 1) / 3f }, modifier = Modifier.fillMaxWidth(), color = Gold, trackColor = Gold.copy(alpha = 0.2f))
            Text(stringResource(q.title), color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            SignalOptionRows(q.options, wide) { option, optionModifier ->
                val selected = option in choices
                Surface(onClick = {
                    session = session.toggle(option, q.options, q.exclusive)
                }, modifier = optionModifier, shape = RoundedCornerShape(20.dp), color = if (selected) Color(0xFF66522E) else Color(0xFF302B24)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(option), color = Light, modifier = Modifier.weight(1f))
                        if (selected) SignalIcon(SignalGlyph.CHECK, Gold, Modifier.size(22.dp))
                    }
                }
            }
            Button(onClick = { session = session.advance(false) }, enabled = choices.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_034)) }
            TextButton(onClick = { session = session.advance(true) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.signals_035), color = Gold) }
        } else {
            Text(stringResource(Res.string.signals_036), color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            SignalSummaryCards(wide, Gold, listOf(Res.string.signals_summary_mood, Res.string.signals_summary_wishes, Res.string.signals_summary_limits), listOf(SignalGlyph.SUN, SignalGlyph.HEART, SignalGlyph.SHIELD), true) { player, index ->
                session.summaryAnswer(player, index).map { stringResource(it) }
            }
            val sharedLimits = session.summaryAnswer(0, 2) + session.summaryAnswer(1, 2)
            val sharedMoods = session.summaryAnswer(0, 0) + session.summaryAnswer(1, 0)
            val advice = beforeAdvice(sharedLimits, sharedMoods)
            SignalSummaryAdvice(Gold, advice)
            Text(stringResource(Res.string.signals_summary_consent), color = Muted, fontSize = 13.sp)
            SignalSummaryPrivacy(Gold)
            Button(onClick = { session = session.reset(); onFinish() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_043)) }
        }
    }
}
