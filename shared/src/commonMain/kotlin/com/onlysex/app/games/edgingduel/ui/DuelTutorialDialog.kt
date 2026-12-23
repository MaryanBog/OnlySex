package com.onlysex.app.games.edgingduel.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.onlysex.app.games.edgingduel.theme.*
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuelTutorialDialog(onDismiss: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    val titles = listOf(
        stringResource(Res.string.duel_tut_1_title),
        stringResource(Res.string.duel_tut_2_title),
        stringResource(Res.string.duel_tut_3_title)
    )
    val bodies = listOf(
        stringResource(Res.string.duel_tut_1_body),
        stringResource(Res.string.duel_tut_2_body),
        stringResource(Res.string.duel_tut_3_body)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DuelSurface,
        titleContentColor = DuelAccent,
        textContentColor = DuelText,
        shape = RoundedCornerShape(18.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${page + 1} / 3",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuelSecondaryText
                )
                Text(
                    text = titles[page],
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Text(
                text = bodies[page],
                style = MaterialTheme.typography.bodyMedium,
                color = DuelText
            )
        },
        confirmButton = {
            Button(
                onClick = { if (page < 2) page++ else onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground)
            ) {
                Text(
                    text = stringResource(if (page < 2) Res.string.duel_tut_next else Res.string.duel_tut_got_it),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            if (page > 0) {
                TextButton(onClick = { page-- }) {
                    Text("← ${stringResource(Res.string.common_back)}", color = DuelSecondaryText)
                }
            }
        }
    )
}
