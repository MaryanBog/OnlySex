package com.onlysex.app.games.intimatesignals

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

private data class ReflectionQuestion(val title: String, val options: List<String>)
private val reflectionQuestions = listOf(
    ReflectionQuestion("How do you feel now?", listOf("Happy", "Connected", "Relaxed", "Excited", "Thoughtful", "Uncomfortable")),
    ReflectionQuestion("What did you enjoy most?", listOf("Affection", "Communication", "Attention", "Trust", "Playfulness", "Feeling understood")),
    ReflectionQuestion("What would you like next time?", listOf("More affection", "More communication", "More time", "More variety", "More spontaneity", "Something different", "Nothing to change"))
)
private val AfterAccent = Color(0xFF5EEAD4)
private val AfterLight = Color(0xFFE7F7F3)
private val AfterMuted = Color(0xFFA8BDB8)

@Composable
internal fun AfterScreen(onFinish: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    var handover by remember { mutableStateOf(false) }
    var choices by remember { mutableStateOf(emptySet<String>()) }
    var custom by remember { mutableStateOf("") }
    var share by remember { mutableStateOf(false) }
    var answers by remember { mutableStateOf(emptyMap<Int, List<String>>()) }

    fun advance(skip: Boolean) {
        if (!skip && share) {
            val selected = choices.toList() + listOfNotNull(custom.trim().takeIf { it.isNotEmpty() })
            if (selected.isNotEmpty()) answers = answers + (step to selected)
        }
        choices = emptySet()
        custom = ""
        share = false
        step++
        if (step == 3 || step == 6) handover = true
    }

    Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("AFTER", color = AfterAccent, fontWeight = FontWeight.Bold)
        if (handover) {
            Text(if (step == 3) "Pass the phone to Player 2" else "Review together", color = AfterLight, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (step == 3) "Private answers have been cleared. Let your partner answer independently." else "Only answers explicitly marked for sharing will appear.", color = AfterMuted)
            Button(onClick = { handover = false }, modifier = Modifier.fillMaxWidth()) {
                Text(if (step == 3) "I'm ready" else "Show shared answers")
            }
        } else if (step < 6) {
            val q = reflectionQuestions[step % 3]
            Text("Player ${step / 3 + 1} · ${step % 3 + 1}/3", color = AfterMuted)
            LinearProgressIndicator(progress = { (step % 3 + 1) / 3f }, modifier = Modifier.fillMaxWidth(), color = AfterAccent)
            Text(q.title, color = AfterLight, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("There is no right or wrong answer. Choose what applies to you.", color = AfterMuted)
            q.options.forEach { option ->
                val selected = option in choices
                Surface(onClick = {
                    choices = when {
                        selected -> choices - option
                        step % 3 == 2 && option == q.options.last() -> setOf(option)
                        step % 3 == 2 -> (choices - q.options.last()) + option
                        else -> choices + option
                    }
                    if (step % 3 == 2 && option == q.options.last() && !selected) custom = ""
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = if (selected) Color(0xFF24675B) else Color(0xFF292331)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(option, color = AfterLight, modifier = Modifier.weight(1f))
                        if (selected) SignalIcon(SignalGlyph.CHECK, AfterAccent, Modifier.size(22.dp))
                    }
                }
            }
            OutlinedTextField(value = custom, onValueChange = {
                custom = it.take(300)
                if (step % 3 == 2 && custom.isNotBlank()) choices = choices - q.options.last()
            }, label = { Text("Your own answer (optional)") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = share, onCheckedChange = { share = it }, colors = CheckboxDefaults.colors(checkedColor = AfterAccent, checkmarkColor = Color(0xFF101719), uncheckedColor = Color(0xFFA8BDB8)))
                Text("Share these answers with my partner", color = AfterLight)
            }
            Text("Unshared answers are discarded. You do not have to discuss anything you prefer to keep private.", color = AfterMuted, fontSize = 13.sp)
            Button(onClick = { advance(false) }, enabled = choices.isNotEmpty() || custom.isNotBlank(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), colors = ButtonDefaults.buttonColors(containerColor = AfterAccent, contentColor = Color(0xFF101719))) { Text("Continue") }
            TextButton(onClick = { advance(true) }, modifier = Modifier.fillMaxWidth()) { Text("Skip question", color = AfterAccent) }
        } else {
            Text("Your moment together", color = AfterLight, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            val discomfort = (answers[0].orEmpty() + answers[3].orEmpty()).contains("Uncomfortable")
            if (discomfort) {
                Surface(color = Color(0xFF42343A), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("A partner shared discomfort. Give them space and listen if they wish to talk. There is no obligation to continue or explain.", color = AfterLight, modifier = Modifier.padding(16.dp))
                }
            }
            if (answers.isEmpty()) Text("No answers were shared. You can finish without discussing anything.", color = AfterMuted)
            for (player in 0..1) {
                val shared = (0..2).mapNotNull { index -> answers[player * 3 + index]?.let { reflectionQuestions[index].title to it } }
                if (shared.isNotEmpty()) {
                    Text("Player ${player + 1}", color = AfterAccent, fontWeight = FontWeight.Bold)
                    shared.forEach { (question, values) ->
                        Text(question, color = AfterMuted, fontSize = 13.sp)
                        Text(values.joinToString(" · "), color = AfterLight)
                    }
                }
            }
            if (answers.isNotEmpty() && !discomfort) Text("If you both wish, share what you appreciated and listen to each other's wishes for next time.", color = AfterLight)
            Text("Your answers will not be saved.", color = AfterMuted, fontSize = 13.sp)
            Button(onClick = {
                answers = emptyMap()
                choices = emptySet()
                custom = ""
                share = false
                onFinish()
            }, modifier = Modifier.fillMaxWidth()) { Text("Finish") }
        }
    }
}
