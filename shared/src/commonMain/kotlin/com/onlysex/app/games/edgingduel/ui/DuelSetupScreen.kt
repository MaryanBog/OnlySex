package com.onlysex.app.games.edgingduel.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.core.localization.customAppLocale
import com.onlysex.app.games.edgingduel.engine.DuelPlayerInfo
import com.onlysex.app.games.edgingduel.engine.totemEmoji
import com.onlysex.app.games.edgingduel.model.*
import com.onlysex.app.games.edgingduel.theme.*
import com.onlysex.app.games.onlysex.data.TotemRepository
import com.onlysex.app.games.onlysex.model.Totem
import kotlinx.coroutines.CancellationException
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuelSetupScreen(
    onStartGame: (DuelSettings, List<DuelPlayerInfo>) -> Unit,
    onBackToHub: () -> Unit
) {
    var step by remember { mutableStateOf(0) }
    var showTutorial by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(DuelSettings()) }
    var totems by remember(customAppLocale) { mutableStateOf<List<Totem>?>(null) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(customAppLocale) {
        failed = false
        try { totems = TotemRepository.getTotems() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { failed = true }
    }

    val available = totems.orEmpty().distinctBy { it.id }
    val modeLabels = listOf(
        stringResource(Res.string.duel_duel),
        stringResource(Res.string.duel_together),
        stringResource(Res.string.duel_chaos)
    )

    fun toPlayerInfos(ids: List<String>): List<DuelPlayerInfo> =
        ids.mapNotNull { id ->
            available.firstOrNull { it.id == id }?.let { t ->
                DuelPlayerInfo(id = t.id, name = t.neutralName, icon = totemEmoji(t.id))
            }
        }

    if (showTutorial) DuelTutorialDialog(onDismiss = { showTutorial = false })

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DuelBackground)
            .safeDrawingPadding()
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { if (step == 0) onBackToHub() else if (step == 4) step = 0 else step-- },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "← ${stringResource(Res.string.common_back)}",
                        color = DuelSecondaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (step in 1..3) {
                    Text(
                        text = "STEP $step / 3",
                        style = MaterialTheme.typography.labelMedium,
                        color = DuelAccent,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "EDGING DUEL",
                        style = MaterialTheme.typography.labelMedium,
                        color = DuelAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (step in 1..3) {
                LinearProgressIndicator(
                    progress = { step / 3f },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = DuelAccent,
                    trackColor = DuelSurface
                )
            }

            when (step) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isLandscape) 180.dp else 280.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(DuelSurface)
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.card_edging_duel),
                            contentDescription = "Edging Duel",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.55f to DuelBackground.copy(alpha = 0.65f),
                                        1.0f to DuelBackground
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Edging Duel",
                                style = MaterialTheme.typography.headlineLarge,
                                color = DuelText,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = stringResource(Res.string.duel_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuelAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Text(
                        text = stringResource(Res.string.duel_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuelSecondaryText
                    )

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val quickIds = available.shuffled().take(2).map { it.id }
                            val quickSettings = DuelSettings(
                                mode = DuelMode.DUEL,
                                level = 2,
                                progressive = false,
                                rounds = DuelRounds.QUICK,
                                totemIds = quickIds
                            )
                            val quickPlayers = toPlayerInfos(quickIds)
                            if (quickPlayers.size == 2) {
                                onStartGame(quickSettings, quickPlayers)
                            }
                        },
                        enabled = available.size >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(stringResource(Res.string.duel_quick), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }

                    OutlinedButton(
                        onClick = { step = 1 },
                        border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(stringResource(Res.string.duel_custom), color = DuelText, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = { showTutorial = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("❓  " + stringResource(Res.string.duel_how_to_play), color = DuelAccent, fontWeight = FontWeight.Bold)
                    }
                }

                1 -> {
                    Text(stringResource(Res.string.duel_mode), style = MaterialTheme.typography.titleLarge, color = DuelText)
                    DuelMode.entries.forEach { mode ->
                        DuelOptionCard(
                            title = modeLabels[mode.ordinal],
                            selected = settings.mode == mode,
                            onClick = { settings = settings.copy(mode = mode) }
                        )
                    }
                }

                2 -> {
                    Text(stringResource(Res.string.duel_players), style = MaterialTheme.typography.titleLarge, color = DuelText)
                    if (totems == null && !failed) Text(stringResource(Res.string.duel_loading), color = DuelSecondaryText)
                    if (failed || (totems != null && available.size < 2)) Text(stringResource(Res.string.duel_load_error), color = DuelDanger)
                    available.forEach { totem ->
                        val selected = totem.id in settings.totemIds
                        DuelOptionCard(
                            title = "${totemEmoji(totem.id)}  ${totem.neutralName}",
                            selected = selected,
                            onClick = {
                                settings = settings.copy(
                                    totemIds = if (selected) settings.totemIds - totem.id
                                    else if (settings.totemIds.size < 2) settings.totemIds + totem.id
                                    else settings.totemIds
                                )
                            }
                        )
                    }
                }

                3 -> {
                    Text(stringResource(Res.string.duel_params), style = MaterialTheme.typography.titleLarge, color = DuelText)
                    Text(stringResource(Res.string.duel_level), color = DuelSecondaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { level ->
                            val isSel = settings.level == level
                            Surface(
                                modifier = Modifier.weight(1f).height(44.dp).clickable { settings = settings.copy(level = level) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) DuelAccent else DuelSurface,
                                border = BorderStroke(1.dp, if (isSel) DuelAccent else DuelSecondaryText.copy(alpha = 0.25f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = level.toString(),
                                        color = if (isSel) DuelBackground else DuelText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    DuelOptionCard(stringResource(Res.string.duel_fixed), !settings.progressive) { settings = settings.copy(progressive = false) }
                    DuelOptionCard(stringResource(Res.string.duel_progressive), settings.progressive) { settings = settings.copy(progressive = true) }
                    Text(stringResource(Res.string.duel_rounds), color = DuelSecondaryText)
                    DuelRounds.entries.forEach { rounds ->
                        DuelOptionCard(
                            title = rounds.count?.toString() ?: stringResource(Res.string.duel_endless),
                            selected = settings.rounds == rounds,
                            onClick = { settings = settings.copy(rounds = rounds) }
                        )
                    }
                }

                4 -> {
                    val chosenPlayers = toPlayerInfos(settings.totemIds)
                    Text(stringResource(Res.string.duel_review), style = MaterialTheme.typography.titleLarge, color = DuelText)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = DuelSurface,
                        border = BorderStroke(1.dp, DuelAccent.copy(alpha = 0.35f))
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(modeLabels[settings.mode.ordinal], color = DuelText, fontWeight = FontWeight.Bold)
                            Text(chosenPlayers.joinToString("  vs  ") { "${it.icon} ${it.name}" }, color = DuelAccent, fontWeight = FontWeight.Bold)
                            Text("${stringResource(Res.string.duel_difficulty_summary)}: ${settings.level} / 5", color = DuelSecondaryText)
                            Text(stringResource(if (settings.progressive) Res.string.duel_progressive else Res.string.duel_fixed), color = DuelSecondaryText)
                            Text("${stringResource(Res.string.duel_rounds)}: ${settings.rounds.count?.toString() ?: stringResource(Res.string.duel_endless)}", color = DuelSecondaryText)
                        }
                    }
                    Button(
                        onClick = { onStartGame(settings, chosenPlayers) },
                        enabled = settings.ready && chosenPlayers.size == 2,
                        colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(stringResource(Res.string.duel_start_game), fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = { step = 1 },
                        border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(stringResource(Res.string.duel_edit), color = DuelText)
                    }
                }
            }

            if (step in 1..3) {
                Button(
                    onClick = { step++ },
                    enabled = when (step) { 2 -> settings.totemIds.size == 2; 3 -> settings.ready; else -> true },
                    colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(stringResource(Res.string.common_continue_button), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun DuelOptionCard(title: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) DuelAccent.copy(alpha = 0.16f) else DuelSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) DuelAccent else DuelSecondaryText.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = DuelText, modifier = Modifier.weight(1f))
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = DuelAccent, unselectedColor = DuelSecondaryText)
            )
        }
    }
}
