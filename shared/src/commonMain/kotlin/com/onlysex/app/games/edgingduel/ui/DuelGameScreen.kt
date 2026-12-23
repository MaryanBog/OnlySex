package com.onlysex.app.games.edgingduel.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.core.alert.playTimerAlert
import com.onlysex.app.core.localization.AppLanguage
import com.onlysex.app.core.localization.LocalAppLanguage
import com.onlysex.app.games.edgingduel.engine.*
import com.onlysex.app.games.edgingduel.model.*
import com.onlysex.app.games.edgingduel.theme.*
import kotlinx.coroutines.delay
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun DuelGameScreen(
    settings: DuelSettings,
    players: List<DuelPlayerInfo>,
    onBackToSetup: () -> Unit,
    onExitAndClear: () -> Unit
) {
    var state by remember(settings, players) {
        mutableStateOf(DuelEngine.createSession(settings, players))
    }
    var inspectedCardIndex by remember { mutableStateOf<Int?>(null) }
    var showTutorial by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val isRu = LocalAppLanguage.current == AppLanguage.RUSSIAN

    LaunchedEffect(state.phase, state.roundNumber, state.miniGameRunning) {
        val shouldTick = state.phase == DuelPhase.RUNNING ||
            (state.phase == DuelPhase.MINI_GAME && state.miniGameRunning)
        if (shouldTick) {
            var lastTick = withFrameNanos { it }
            while (state.phase == DuelPhase.RUNNING || (state.phase == DuelPhase.MINI_GAME && state.miniGameRunning)) {
                delay(100L)
                val now = withFrameNanos { it }
                val deltaMs = ((now - lastTick) / 1_000_000L).coerceIn(1L, 300L)
                lastTick = now

                val prevPhase = state.phase
                val prevMgRunning = state.miniGameRunning
                val next = DuelEngine.onTick(state, deltaMs)
                state = next

                if (prevPhase == DuelPhase.RUNNING && next.phase == DuelPhase.OUTCOME_CHECK) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    playTimerAlert()
                }
                if (prevMgRunning && !next.miniGameRunning && next.remainingMs == 0L) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    playTimerAlert()
                }
            }
        }
    }

    if (state.phase == DuelPhase.GAME_OVER) {
        DuelResultsView(
            state = state,
            onFinish = {
                state = DuelEngine.createSession(DuelSettings(), emptyList())
                onExitAndClear()
            }
        )
        return
    }

    if (state.phase == DuelPhase.MINI_GAME && state.activeMiniGame != null) {
        DuelMiniGameView(
            state = state,
            isRu = isRu,
            onStartTimer = { state = DuelEngine.startMiniGameTimer(state) },
            onComplete = { won -> state = DuelEngine.completeMiniGame(state, won) },
            onStopGame = { state = DuelEngine.stopUnconditionally(state) }
        )
        return
    }

    if (showTutorial) DuelTutorialDialog(onDismiss = { showTutorial = false })

    // Tactical Card Effect Dialog
    val cardIdx = inspectedCardIndex
    if (cardIdx != null && cardIdx in state.activeHand.indices) {
        val card = state.activeHand[cardIdx]
        AlertDialog(
            onDismissRequest = { inspectedCardIndex = null },
            containerColor = DuelSurface,
            titleContentColor = DuelText,
            textContentColor = DuelSecondaryText,
            title = {
                Text("${card.icon}  ${if (isRu) card.titleRu else card.titleEn}", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(if (isRu) card.descRu else card.descEn)
            },
            confirmButton = {
                Button(
                    onClick = {
                        state = DuelEngine.useTacticalCard(state, cardIdx)
                        inspectedCardIndex = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground)
                ) {
                    Text(stringResource(Res.string.duel_card_activate), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectedCardIndex = null }) {
                    Text(stringResource(Res.string.common_back), color = DuelSecondaryText)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuelBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBackToSetup,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text("← ${stringResource(Res.string.common_back)}", color = DuelSecondaryText, fontWeight = FontWeight.SemiBold)
            }

            Text(
                text = state.settings.mode.name,
                style = MaterialTheme.typography.labelLarge,
                color = DuelAccent,
                fontWeight = FontWeight.Bold
            )

            val roundLabel = if (state.isEndless) {
                "${stringResource(Res.string.duel_round_label)} ${state.roundNumber}"
            } else {
                "${stringResource(Res.string.duel_round_label)} ${state.roundNumber}/${state.totalRounds}"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(roundLabel, style = MaterialTheme.typography.titleMedium, color = DuelText, fontWeight = FontWeight.Bold)
                TextButton(onClick = { showTutorial = true }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                    Text("❓", fontSize = 16.sp)
                }
            }
        }

        PlayersHeaderRow(state)

        // Random Event Banner (if triggered this round)
        state.currentEvent?.let { ev ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DuelSecondaryAccent.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, DuelSecondaryAccent)
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${ev.icon} ${stringResource(Res.string.duel_event_badge)}: ${if (isRu) ev.titleRu else ev.titleEn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = DuelSecondaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isRu) ev.descRu else ev.descEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = DuelText
                    )
                }
            }
        }

        RoundChallengeCard(state, isRu)

        // Center Timer & Controls
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(168.dp)) {
                CircularProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxSize(),
                    color = if (state.phase == DuelPhase.RUNNING) DuelAccent else DuelSecondaryText.copy(alpha = 0.4f),
                    trackColor = DuelSurface,
                    strokeWidth = 6.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.formattedTimer, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp), color = DuelText, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(Res.string.duel_timer_remaining), style = MaterialTheme.typography.labelSmall, color = DuelSecondaryText)
                }
            }

            when (state.phase) {
                DuelPhase.READY_CHECK -> {
                    Text(stringResource(Res.string.duel_status_ready), style = MaterialTheme.typography.bodySmall, color = DuelSecondaryText, textAlign = TextAlign.Center)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { state = DuelEngine.confirmReady(state) },
                            colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(stringResource(Res.string.duel_btn_ready), fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = { state = DuelEngine.skipWithoutPenalty(state) },
                            border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(stringResource(Res.string.duel_btn_skip), color = DuelSecondaryText)
                        }
                    }
                }

                DuelPhase.RUNNING -> {
                    Text(stringResource(Res.string.duel_status_running), style = MaterialTheme.typography.bodySmall, color = DuelText)
                    OutlinedButton(
                        onClick = { state = DuelEngine.skipWithoutPenalty(state) },
                        border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(Res.string.duel_btn_skip_no_penalty), color = DuelSecondaryText)
                    }
                }

                DuelPhase.PAUSED -> {
                    Text(stringResource(Res.string.duel_status_paused), style = MaterialTheme.typography.bodySmall, color = DuelAccent)
                    Button(
                        onClick = { state = DuelEngine.resume(state) },
                        colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(stringResource(Res.string.duel_btn_resume), fontWeight = FontWeight.ExtraBold)
                    }
                }

                DuelPhase.OUTCOME_CHECK -> {
                    Text(stringResource(Res.string.duel_status_outcome), style = MaterialTheme.typography.bodySmall, color = DuelText, textAlign = TextAlign.Center)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { state = DuelEngine.recordOutcome(state, completed = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(stringResource(Res.string.duel_btn_completed), fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = { state = DuelEngine.recordOutcome(state, completed = false) },
                            border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(stringResource(Res.string.duel_btn_skipped), color = DuelSecondaryText)
                        }
                    }
                }

                else -> Unit
            }
        }

        // Tactical Cards Strip with Privacy Hide/Reveal
        DuelCardsGrid(
            state = state,
            isRu = isRu,
            onToggleReveal = { state = DuelEngine.toggleHandVisibility(state) },
            onCardClick = { index -> inspectedCardIndex = index }
        )

        // Bottom Controls: PAUSE / RESUME and STOP
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isPaused = state.phase == DuelPhase.PAUSED
            OutlinedButton(
                onClick = {
                    state = if (isPaused) DuelEngine.resume(state) else DuelEngine.pause(state)
                },
                enabled = state.phase == DuelPhase.RUNNING || state.phase == DuelPhase.PAUSED,
                border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(
                    text = stringResource(if (isPaused) Res.string.duel_btn_resume_short else Res.string.duel_btn_pause),
                    color = DuelText,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { state = DuelEngine.stopUnconditionally(state) },
                colors = ButtonDefaults.buttonColors(containerColor = DuelDanger, contentColor = DuelText),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(
                    text = stringResource(Res.string.duel_stop_button),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RoundChallengeCard(state: DuelSessionState, isRu: Boolean) {
    val taskRes = when (state.promptIndex % 6) {
        0 -> Res.string.duel_task_1
        1 -> Res.string.duel_task_2
        2 -> Res.string.duel_task_3
        3 -> Res.string.duel_task_4
        4 -> Res.string.duel_task_5
        else -> Res.string.duel_task_6
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DuelSurface,
        border = BorderStroke(1.dp, DuelAccent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(Res.string.duel_main_round_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuelAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${stringResource(Res.string.duel_level_short)} ${state.effectiveLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuelSecondaryText
                )
            }
            Text(
                text = stringResource(taskRes, state.activePlayer.name, state.opponentPlayer.name),
                fontSize = 17.sp, lineHeight = 23.sp,
                color = DuelText
            )
            if (state.activeCardsInRound.isNotEmpty()) {
                val activeEffects = state.activeCardsInRound.joinToString(" • ") {
                    "${it.icon} ${if (isRu) it.titleRu else it.titleEn}"
                }
                Text(
                    text = activeEffects,
                    style = MaterialTheme.typography.labelSmall,
                    color = DuelSecondaryAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PlayersHeaderRow(state: DuelSessionState) {
    if (state.settings.mode == DuelMode.TOGETHER) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = DuelSurface,
            border = BorderStroke(1.dp, DuelAccent.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "${state.players[0].icon} ${state.players[0].name}  +  ${state.players[1].icon} ${state.players[1].name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DuelText
                )
                Text(
                    text = "${state.teamScore}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DuelAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(Res.string.duel_team_role),
                    style = MaterialTheme.typography.labelSmall,
                    color = DuelSecondaryText
                )
            }
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        state.players.forEachIndexed { idx, player ->
            val isActive = idx == state.activePlayerIndex
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = DuelSurface,
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) DuelAccent else DuelSecondaryText.copy(alpha = 0.2f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(text = player.icon, fontSize = 24.sp)
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isActive) DuelAccent else DuelSecondaryText,
                        maxLines = 1
                    )
                    Text(
                        text = "${state.scores.getOrElse(idx) { 0 }}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DuelText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(if (isActive) Res.string.duel_role_active else Res.string.duel_role_opponent),
                        style = MaterialTheme.typography.labelSmall,
                        color = DuelSecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun DuelMiniGameView(
    state: DuelSessionState,
    isRu: Boolean,
    onStartTimer: () -> Unit,
    onComplete: (Boolean) -> Unit,
    onStopGame: () -> Unit
) {
    val mg = state.activeMiniGame ?: return
    Column(
        modifier = Modifier.fillMaxSize().background(DuelBackground).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.duel_minigame_badge), style = MaterialTheme.typography.labelLarge, color = DuelSecondaryAccent, fontWeight = FontWeight.ExtraBold)
            OutlinedButton(onClick = onStopGame, border = BorderStroke(1.dp, DuelDanger), colors = ButtonDefaults.outlinedButtonColors(contentColor = DuelDanger)) {
                Text(stringResource(Res.string.duel_stop_button), fontWeight = FontWeight.Bold)
            }
        }
        Text(mg.icon, fontSize = 52.sp)
        Text(if (isRu) mg.titleRu else mg.titleEn, style = MaterialTheme.typography.headlineMedium, color = DuelText, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = DuelSurface, border = BorderStroke(1.dp, DuelSecondaryAccent.copy(alpha = 0.5f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isRu) mg.rulesRu else mg.rulesEn, fontSize = 17.sp, lineHeight = 23.sp, color = DuelText, textAlign = TextAlign.Center)
                Text("+${mg.rewardPoints} ${stringResource(Res.string.duel_points_suffix)}", style = MaterialTheme.typography.labelLarge, color = DuelAccent, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(168.dp)) {
            CircularProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxSize(), color = DuelSecondaryAccent, trackColor = DuelSurface, strokeWidth = 6.dp)
            Text(state.formattedTimer, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp), color = DuelText, fontWeight = FontWeight.ExtraBold)
        }
        if (!state.miniGameRunning && state.remainingMs > 0L) {
            Button(onClick = onStartTimer, colors = ButtonDefaults.buttonColors(containerColor = DuelSecondaryAccent, contentColor = DuelText), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(stringResource(Res.string.duel_minigame_start), fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { onComplete(true) }, colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                Text(stringResource(Res.string.duel_btn_completed), fontWeight = FontWeight.ExtraBold)
            }
            OutlinedButton(onClick = { onComplete(false) }, border = BorderStroke(1.dp, DuelSecondaryText.copy(alpha = 0.4f)), shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
                Text(stringResource(Res.string.duel_btn_skipped), color = DuelSecondaryText)
            }
        }
    }
}

@Composable
private fun DuelResultsView(state: DuelSessionState, onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(DuelBackground).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(Res.string.duel_results_title), style = MaterialTheme.typography.headlineMedium, color = DuelText, fontWeight = FontWeight.Bold)
        if (state.stoppedEarly) Text(stringResource(Res.string.duel_stopped_notice), fontSize = 17.sp, lineHeight = 23.sp, color = DuelSecondaryText, textAlign = TextAlign.Center)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = DuelSurface, border = BorderStroke(1.dp, DuelAccent.copy(alpha = 0.4f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${stringResource(Res.string.duel_rounds_played)}: ${state.roundNumber}", style = MaterialTheme.typography.titleMedium, color = DuelText)
                if (state.settings.mode == DuelMode.TOGETHER) {
                    Text("${stringResource(Res.string.duel_team_score)}: ${state.teamScore}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DuelAccent)
                } else {
                    val p0 = state.scores.getOrElse(0) { 0 }
                    val p1 = state.scores.getOrElse(1) { 0 }
                    val winnerText = when {
                        p0 > p1 -> "${stringResource(Res.string.duel_winner_label)}: ${state.players[0].icon} ${state.players[0].name}"
                        p1 > p0 -> "${stringResource(Res.string.duel_winner_label)}: ${state.players[1].icon} ${state.players[1].name}"
                        else -> stringResource(Res.string.duel_tie_label)
                    }
                    Text(winnerText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DuelAccent)
                    state.players.forEachIndexed { idx, player ->
                        Text("${player.icon} ${player.name}: ${state.scores.getOrElse(idx) { 0 }} (${stringResource(Res.string.duel_completed_label)}: ${state.completedCounts.getOrElse(idx) { 0 }})", color = DuelText)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onFinish, colors = ButtonDefaults.buttonColors(containerColor = DuelAccent, contentColor = DuelBackground), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text(stringResource(Res.string.duel_back_to_hub), fontWeight = FontWeight.ExtraBold)
        }
    }
}
