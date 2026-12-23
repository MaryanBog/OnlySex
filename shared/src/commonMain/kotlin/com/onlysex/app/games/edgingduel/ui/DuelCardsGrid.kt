package com.onlysex.app.games.edgingduel.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.games.edgingduel.engine.DuelSessionState
import com.onlysex.app.games.edgingduel.theme.*
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuelCardsGrid(
    state: DuelSessionState,
    isRu: Boolean,
    onToggleReveal: () -> Unit,
    onCardClick: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "${stringResource(Res.string.duel_tactical_cards_header)} (${state.activePlayer.icon} ${state.activePlayer.name})",
                style = MaterialTheme.typography.labelLarge,
                color = DuelSecondaryText,
                fontWeight = FontWeight.Bold
            )
            Text("${state.activeHand.size}/5", style = MaterialTheme.typography.labelLarge, color = DuelAccent)
        }

        if (!state.handRevealed) {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleReveal),
                shape = RoundedCornerShape(14.dp),
                color = DuelSurface,
                border = BorderStroke(1.dp, DuelAccent.copy(alpha = 0.5f))
            ) {
                Box(Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                    Text("🔒  ${stringResource(Res.string.duel_cards_hidden_prompt)}", style = MaterialTheme.typography.titleMedium, color = DuelAccent, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            state.activeHand.mapIndexed { i, c -> i to c }.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (idx, card) ->
                        Surface(
                            modifier = Modifier.weight(1f).clickable { onCardClick(idx) },
                            shape = RoundedCornerShape(14.dp),
                            color = DuelSurface,
                            border = BorderStroke(1.dp, DuelAccent.copy(alpha = 0.45f))
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(card.icon, fontSize = 24.sp)
                                Text(if (isRu) card.titleRu else card.titleEn, fontSize = 14.sp, lineHeight = 18.sp, color = DuelText, fontWeight = FontWeight.Bold, maxLines = 2)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            TextButton(onClick = onToggleReveal, modifier = Modifier.align(Alignment.End)) {
                Text("🙈 ${stringResource(Res.string.duel_cards_hide_btn)}", style = MaterialTheme.typography.labelMedium, color = DuelSecondaryText)
            }
        }
    }
}
