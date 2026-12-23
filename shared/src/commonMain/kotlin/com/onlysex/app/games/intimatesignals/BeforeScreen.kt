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

private data class BeforeQuestion(val title: StringResource, val options: List<StringResource>)
private data class BeforeAnswer(val choices: Set<StringResource>)
private val questions = listOf(
    BeforeQuestion(Res.string.signals_003, listOf(Res.string.signals_004, Res.string.signals_005, Res.string.signals_006, Res.string.signals_007, Res.string.signals_008, Res.string.signals_009)),
    BeforeQuestion(Res.string.signals_010, listOf(Res.string.signals_011, Res.string.signals_012, Res.string.signals_013, Res.string.signals_014, Res.string.signals_015, Res.string.signals_016)),
    BeforeQuestion(Res.string.signals_017, listOf(Res.string.signals_018, Res.string.signals_019, Res.string.signals_020, Res.string.signals_021, Res.string.signals_022, Res.string.signals_023))
)
private val Gold = Color(0xFFE5BB79)
private val Light = Color(0xFFE7F7F3)
private val Muted = Color(0xFFA8BDB8)

@Composable
internal fun BeforeScreen(wide: Boolean, onFinish: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf(0) }
    var handover by remember { mutableStateOf(false) }
    var choices by remember { mutableStateOf(emptySet<StringResource>()) }

    // Submitted answers are retained only in this composition.
    var answers by remember { mutableStateOf(emptyMap<Int, BeforeAnswer>()) }
    fun advance(skip: Boolean) {
        if (!skip && choices.isNotEmpty()) {
            answers = answers + (step to BeforeAnswer(choices.toSet()))
        }
        choices = emptySet()
        step++
        if (step == 3 || step == 6) handover = true
    }
    Column(Modifier.widthIn(max = if (wide) 760.dp else 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(Res.string.signals_024), color = Gold, fontWeight = FontWeight.Bold)
        if (!started) {
            Text(stringResource(Res.string.signals_intro_title), color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(Res.string.signals_031), color = Muted)
            Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_034)) }
        } else if (handover) {
            Text(if (step == 3) stringResource(Res.string.signals_025) else stringResource(Res.string.signals_026), color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (step == 3) stringResource(Res.string.signals_027) else stringResource(Res.string.signals_028), color = Muted)
            Button(onClick = { handover = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(if (step == 3) stringResource(Res.string.signals_029) else stringResource(Res.string.signals_030)) }
        } else if (step < 6) {
            val q = questions[step % 3]
            Text(stringResource(Res.string.signals_001, step / 3 + 1, step % 3 + 1), color = Muted)
            LinearProgressIndicator(progress = { (step % 3 + 1) / 3f }, modifier = Modifier.fillMaxWidth(), color = Gold, trackColor = Gold.copy(alpha = 0.2f))
            Text(stringResource(q.title), color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            SignalOptionRows(q.options, wide) { option, optionModifier ->
                val selected = option in choices
                Surface(onClick = {
                    choices = if (selected) choices - option else if (step % 3 == 2 && option == q.options.last()) setOf(option) else if (step % 3 == 2) (choices - q.options.last()) + option else choices + option
                }, modifier = optionModifier, shape = RoundedCornerShape(14.dp), color = if (selected) Color(0xFF66522E) else Color(0xFF292331)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(option), color = Light, modifier = Modifier.weight(1f))
                        if (selected) SignalIcon(SignalGlyph.CHECK, Gold, Modifier.size(22.dp))
                    }
                }
            }
            Button(onClick = { advance(false) }, enabled = choices.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_034)) }
            TextButton(onClick = { advance(true) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.signals_035), color = Gold) }
        } else {
            Text(stringResource(Res.string.signals_036), color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            SignalSummaryCards(wide, Gold, listOf(Res.string.signals_summary_mood, Res.string.signals_summary_wishes, Res.string.signals_summary_limits), listOf(SignalGlyph.SUN, SignalGlyph.HEART, SignalGlyph.SHIELD), true) { player, index ->
                answers[player * 3 + index]?.choices.orEmpty().map { stringResource(it) }
            }
            val sharedLimits = listOfNotNull(answers[2], answers[5]).flatMap { it.choices }.toSet()
            val sharedMoods = listOfNotNull(answers[0], answers[3]).flatMap { it.choices }.toSet()
            val advice = when {
                Res.string.signals_022 in sharedLimits -> Res.string.signals_039
                Res.string.signals_008 in sharedMoods || Res.string.signals_009 in sharedMoods || Res.string.signals_019 in sharedLimits -> Res.string.signals_040
                Res.string.signals_020 in sharedLimits || Res.string.signals_021 in sharedLimits -> Res.string.signals_041
                else -> Res.string.signals_summary_talk
            }
            SignalSummaryAdvice(Gold, advice)
            Text(stringResource(Res.string.signals_summary_consent), color = Muted, fontSize = 13.sp)
            SignalSummaryPrivacy(Gold)
            Button(onClick = { answers = emptyMap(); onFinish() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_043)) }
        }
    }
}
