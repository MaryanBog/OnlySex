package com.onlysex.app.games.secretdesires.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.core.localization.AppLanguage
import com.onlysex.app.games.secretdesires.engine.DesiresEngine
import com.onlysex.app.games.secretdesires.model.DesiresSession
import com.onlysex.app.games.secretdesires.model.DesiresPhase
import com.onlysex.app.games.secretdesires.model.SwipeVote
import com.onlysex.app.games.secretdesires.model.DesireCard
import com.onlysex.app.games.secretdesires.model.DesireCategory
import com.onlysex.app.core.model.Gender
import com.onlysex.app.core.theme.OnlySexBackground
import com.onlysex.app.core.theme.OnlySexSecondaryText
import com.onlysex.app.core.theme.OnlySexSurface
import com.onlysex.app.core.theme.OnlySexText
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun DesiresScreen(
    selectedLanguage: AppLanguage,
    onBackToHub: () -> Unit
) {
    val isRu = selectedLanguage == AppLanguage.RUSSIAN

    var session by remember { mutableStateOf(DesiresSession()) }
    val (phase, playerCount, playerGenders, selectedCategories, activeDeck,
        currentPlayerIndex, currentCardIndex, allVotes) = session

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OnlySexBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DesiresCyan.copy(alpha = 0.16f),
                            DesiresViolet.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            when (phase) {
                DesiresPhase.WELCOME -> {
                    DesiresWelcomeView(
                        onStart = { session = session.copy(phase = DesiresPhase.PLAYERS) },
                        onBack = onBackToHub
                    )
                }

                DesiresPhase.PLAYERS -> {
                    DesiresPlayersView(
                        playerCount = playerCount,
                        playerGenders = playerGenders,
                        onPlayerCountChange = { session = session.copy(playerCount = it) },
                        onGenderCycle = { idx ->
                            session = DesiresEngine.cycleGender(session, idx)
                        },
                        onContinue = { session = session.copy(phase = DesiresPhase.CATEGORIES) },
                        onBack = { session = session.copy(phase = DesiresPhase.WELCOME) }
                    )
                }

                DesiresPhase.CATEGORIES -> {
                    DesiresCategoriesView(
                        isRu = isRu,
                        playerCount = playerCount,
                        selectedCategories = selectedCategories,
                        onToggleCategory = { cat ->
                            session = DesiresEngine.toggleCategory(session, cat)
                        },
                        onSelectAll = {
                            session = session.copy(selectedCategories = DesireCategory.entries.toSet())
                        },
                        onStartSwiping = {
                            session = DesiresEngine.startRound(session)
                        },
                        onBack = { session = session.copy(phase = DesiresPhase.PLAYERS) }
                    )
                }

                DesiresPhase.PASS_DEVICE -> {
                    PassDeviceView(
                        playerIndex = currentPlayerIndex,
                        gender = playerGenders[currentPlayerIndex],
                        onReady = {
                            session = DesiresEngine.ready(session)
                        },
                        onBack = { session = session.copy(phase = DesiresPhase.CATEGORIES) }
                    )
                }

                DesiresPhase.SWIPING -> {
                    val card = activeDeck.getOrNull(currentCardIndex)
                    if (card == null) {
                        LaunchedEffect(session) { session = DesiresEngine.advancePlayer(session) }
                    } else {
                        SwipeDeckView(
                            isRu = isRu,
                            playerIndex = currentPlayerIndex,
                            card = card,
                            nextCard = activeDeck.getOrNull(currentCardIndex + 1),
                            cardNumber = currentCardIndex + 1,
                            totalCards = activeDeck.size,
                            onVote = { vote ->
                                session = DesiresEngine.vote(session, vote)
                            },
                            onExit = { session = session.copy(phase = DesiresPhase.CATEGORIES) }
                        )
                    }
                }

                DesiresPhase.RESULTS -> {
                    MatchesResultView(
                        isRu = isRu,
                        deck = activeDeck,
                        playerCount = playerCount,
                        allVotes = allVotes,
                        onPlayAgain = { session = session.copy(phase = DesiresPhase.CATEGORIES) },
                        onBackToHub = onBackToHub
                    )
                }
            }
        }
    }
}
