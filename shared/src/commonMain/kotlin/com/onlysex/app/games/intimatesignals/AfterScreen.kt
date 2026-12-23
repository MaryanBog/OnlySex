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

private data class ReflectionQuestion(val title: StringResource, val options: List<StringResource>)
private data class SharedReflection(val choices: List<StringResource>, val custom: String)
private val reflectionQuestions = listOf(
    ReflectionQuestion(Res.string.signals_065, listOf(Res.string.signals_066, Res.string.signals_067, Res.string.signals_004, Res.string.signals_068, Res.string.signals_069, Res.string.signals_070)),
    ReflectionQuestion(Res.string.signals_071, listOf(Res.string.signals_011, Res.string.signals_072, Res.string.signals_073, Res.string.signals_074, Res.string.signals_075, Res.string.signals_076)),
    ReflectionQuestion(Res.string.signals_077, listOf(Res.string.signals_078, Res.string.signals_079, Res.string.signals_080, Res.string.signals_081, Res.string.signals_082, Res.string.signals_083, Res.string.signals_084))
)
private val AfterAccent = Color(0xFF5EEAD4)
private val AfterLight = Color(0xFFE7F7F3)
private val AfterMuted = Color(0xFFA8BDB8)

@Composable
internal fun AfterScreen(wide: Boolean, onFinish: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf(0) }
    var handover by remember { mutableStateOf(false) }
    var choices by remember { mutableStateOf(emptySet<StringResource>()) }
    var custom by remember { mutableStateOf("") }

    var answers by remember { mutableStateOf(emptyMap<Int, SharedReflection>()) }

    fun advance(skip: Boolean) {
        if (!skip) {
            if (choices.isNotEmpty() || custom.isNotBlank()) answers = answers + (step to SharedReflection(choices.toList(), custom.trim()))
        }
        choices = emptySet()
        custom = ""
        step++
        if (step == 3 || step == 6) handover = true
    }

    Column(Modifier.widthIn(max = if (wide) 760.dp else 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(Res.string.signals_085), color = AfterAccent, fontWeight = FontWeight.Bold)
        if (!started) {
            Text(stringResource(Res.string.signals_intro_title), color = AfterAccent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(Res.string.signals_087), color = AfterMuted)
            Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AfterAccent, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_034)) }
        } else if (handover) {
            Text(if (step == 3) stringResource(Res.string.signals_025) else stringResource(Res.string.signals_026), color = AfterLight, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (step == 3) stringResource(Res.string.signals_086) else stringResource(Res.string.signals_028), color = AfterMuted)
            Button(onClick = { handover = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AfterAccent, contentColor = Color(0xFF101719))) {
                Text(if (step == 3) stringResource(Res.string.signals_029) else stringResource(Res.string.signals_030))
            }
        } else if (step < 6) {
            val q = reflectionQuestions[step % 3]
            Text(stringResource(Res.string.signals_001, step / 3 + 1, step % 3 + 1), color = AfterMuted)
            LinearProgressIndicator(progress = { (step % 3 + 1) / 3f }, modifier = Modifier.fillMaxWidth(), color = AfterAccent, trackColor = AfterAccent.copy(alpha = 0.2f))
            Text(stringResource(q.title), color = AfterLight, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            SignalOptionRows(q.options, wide) { option, optionModifier ->
                val selected = option in choices
                Surface(onClick = {
                    choices = when {
                        selected -> choices - option
                        step % 3 == 2 && option == q.options.last() -> setOf(option)
                        step % 3 == 2 -> (choices - q.options.last()) + option
                        else -> choices + option
                    }
                    if (step % 3 == 2 && option == q.options.last() && !selected) custom = ""
                }, modifier = optionModifier, shape = RoundedCornerShape(14.dp), color = if (selected) Color(0xFF24675B) else Color(0xFF292331)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(option), color = AfterLight, modifier = Modifier.weight(1f))
                        if (selected) SignalIcon(SignalGlyph.CHECK, AfterAccent, Modifier.size(22.dp))
                    }
                }
            }
            OutlinedTextField(value = custom, onValueChange = {
                custom = it.take(300)
                if (step % 3 == 2 && custom.isNotBlank()) choices = choices - q.options.last()
            }, label = { Text(stringResource(Res.string.signals_088)) }, modifier = Modifier.fillMaxWidth(), maxLines = 3, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AfterAccent, focusedLabelColor = AfterAccent, cursorColor = AfterAccent))
            Button(onClick = { advance(false) }, enabled = choices.isNotEmpty() || custom.isNotBlank(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), colors = ButtonDefaults.buttonColors(containerColor = AfterAccent, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_034)) }
            TextButton(onClick = { advance(true) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.signals_035), color = AfterAccent) }
        } else {
            Text(stringResource(Res.string.signals_090), color = AfterLight, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            val discomfort = (answers[0]?.choices.orEmpty() + answers[3]?.choices.orEmpty()).contains(Res.string.signals_070)
            SignalSummaryCards(wide, AfterAccent, listOf(Res.string.signals_summary_mood, Res.string.signals_summary_enjoyed, Res.string.signals_summary_next), listOf(SignalGlyph.SUN, SignalGlyph.HEART, SignalGlyph.TALK), false) { player, index ->
                val answer = answers[player * 3 + index]
                answer?.choices.orEmpty().map { stringResource(it) } + listOfNotNull(answer?.custom?.takeIf { it.isNotBlank() })
            }
            SignalSummaryAdvice(AfterAccent, when {
                discomfort -> Res.string.signals_091
                answers.isEmpty() -> Res.string.signals_092
                else -> Res.string.signals_093
            })
            SignalSummaryPrivacy(AfterAccent)
            Button(onClick = {
                answers = emptyMap()
                choices = emptySet()
                custom = ""
                onFinish()
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AfterAccent, contentColor = Color(0xFF101719))) { Text(stringResource(Res.string.signals_043)) }
        }
    }
}
