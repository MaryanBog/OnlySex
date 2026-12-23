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

private data class BeforeQuestion(val title: String, val options: List<String>)
private data class BeforeAnswer(val choices: Set<String>)
private val questions = listOf(
    BeforeQuestion("How are you feeling today?", listOf("Relaxed", "Playful", "Affectionate", "Curious", "Tired", "Unsure")),
    BeforeQuestion("What would you like today?", listOf("Affection", "Conversation", "Closeness", "Spontaneity", "A calm moment", "Time to connect")),
    BeforeQuestion("Is there anything you don't want today?", listOf("Pressure", "Rushing", "Surprises", "Trying something new", "Physical intimacy", "No specific limits to share"))
)
private val Gold = Color(0xFFE5BB79)
private val Light = Color(0xFFE7F7F3)
private val Muted = Color(0xFFA8BDB8)

@Composable
internal fun BeforeScreen(onFinish: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    var handover by remember { mutableStateOf(false) }
    var choices by remember { mutableStateOf(emptySet<String>()) }
    var share by remember { mutableStateOf(false) }
    // Only explicitly shared answers are retained, and only in this composition.
    var answers by remember { mutableStateOf(emptyMap<Int, BeforeAnswer>()) }
    fun advance(skip: Boolean) {
        if (!skip && share && choices.isNotEmpty()) {
            answers = answers + (step to BeforeAnswer(choices.toSet()))
        }
        choices = emptySet()
        share = false
        step++
        if (step == 3 || step == 6) handover = true
    }
    Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("BEFORE", color = Gold, fontWeight = FontWeight.Bold)
        if (handover) {
            Text(if (step == 3) "Pass the phone to Player 2" else "Review together", color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(if (step == 3) "Your private choices have been cleared. Let your partner answer independently." else "Only answers explicitly marked for sharing will appear.", color = Muted)
            Button(onClick = { handover = false }, modifier = Modifier.fillMaxWidth()) { Text(if (step == 3) "I'm ready" else "Show shared answers") }
        } else if (step < 6) {
            val q = questions[step % 3]
            Text("Player ${step / 3 + 1} · ${step % 3 + 1}/3", color = Muted)
            LinearProgressIndicator(progress = { (step % 3 + 1) / 3f }, modifier = Modifier.fillMaxWidth(), color = Gold)
            Text(q.title, color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Choose what applies to you. You can skip any question.", color = Muted)
            q.options.forEach { option ->
                val selected = option in choices
                Surface(onClick = {
                    choices = if (selected) choices - option else if (step % 3 == 2 && option == q.options.last()) setOf(option) else if (step % 3 == 2) (choices - q.options.last()) + option else choices + option
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = if (selected) Color(0xFF66522E) else Color(0xFF292331)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(option, color = Light, modifier = Modifier.weight(1f))
                        if (selected) SignalIcon(SignalGlyph.CHECK, Gold, Modifier.size(22.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = share, onCheckedChange = { share = it }, colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color(0xFF101719), uncheckedColor = Color(0xFFA8BDB8)))
                Text("Share these answers with my partner", color = Light)
            }
            Text("Unshared answers are discarded. If a boundary matters, communicate it before continuing.", color = Muted, fontSize = 13.sp)
            Button(onClick = { advance(false) }, enabled = choices.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF101719))) { Text("Continue") }
            TextButton(onClick = { advance(true) }, modifier = Modifier.fillMaxWidth()) { Text("Skip question", color = Gold) }
        } else {
            Text("Your connection today", color = Light, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            for (player in 0..1) {
                Text("Player ${player + 1}", color = Gold, fontWeight = FontWeight.Bold)
                for (index in questions.indices) {
                    val answer = answers[player * 3 + index] ?: continue
                    Text(questions[index].title, color = Muted, fontSize = 13.sp)
                    Text(answer.choices.joinToString(" · "), color = Light)
                }
            }
            if (answers.isEmpty()) Text("No answers were shared.", color = Muted)
            Text("Take a moment to talk", color = Gold, fontWeight = FontWeight.Bold)
            val sharedLimits = listOfNotNull(answers[2], answers[5]).flatMap { it.choices }.toSet()
            val sharedMoods = listOfNotNull(answers[0], answers[3]).flatMap { it.choices }.toSet()
            if ("Physical intimacy" in sharedLimits) Text("Respect the stated boundary. Do not proceed with physical intimacy.", color = Light)
            if ("Tired" in sharedMoods || "Unsure" in sharedMoods || "Rushing" in sharedLimits) Text("Take your time. Check how your partner feels without pressure.", color = Light)
            if ("Surprises" in sharedLimits || "Trying something new" in sharedLimits) Text("Respect the stated limits and discuss changes first.", color = Light)
            Text("Ask what feels comfortable for both of you. Shared answers are not consent; either person can change their mind at any time.", color = Light)
            Button(onClick = { answers = emptyMap(); onFinish() }, modifier = Modifier.fillMaxWidth()) { Text("Finish") }
        }
    }
}
