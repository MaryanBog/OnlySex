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
internal fun MatchesResultView(
    isRu: Boolean,
    deck: List<DesireCard>,
    playerCount: Int,
    allVotes: Map<Int, Map<String, SwipeVote>>,
    onPlayAgain: () -> Unit,
    onBackToHub: () -> Unit
) {
    val (exactMatches, combinedPool) = remember(deck, allVotes, playerCount) {
        DesiresEngine.matches(deck, playerCount, allVotes)
    }

    var currentWinnerIndex by remember { mutableStateOf(0) }
    var showAllList by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(Res.string.desires_result_title),
                color = OnlySexText,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (combinedPool.isNotEmpty()) {
                    stringResource(Res.string.desires_result_count, combinedPool.size)
                } else {
                    stringResource(Res.string.desires_result_empty_sub)
                },
                color = OnlySexSecondaryText,
                fontSize = 14.sp
            )
        }

        if (combinedPool.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = OnlySexSurface,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.desires_no_overlap_title),
                        color = OnlySexText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(Res.string.desires_no_overlap_sub),
                        color = OnlySexSecondaryText,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        } else {
            val winnerCard = combinedPool[currentWinnerIndex % combinedPool.size]
            val isExact = winnerCard in exactMatches
            val cardAccent = if (isExact) DesiresPink else DesiresCyan

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!showAllList) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = OnlySexSurface,
                        border = BorderStroke(2.dp, cardAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(26.dp),
                                ambientColor = cardAccent.copy(alpha = 0.4f),
                                spotColor = cardAccent.copy(alpha = 0.4f)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(cardAccent.copy(alpha = 0.22f), OnlySexSurface)
                                    )
                                )
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = cardAccent.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, cardAccent)
                            ) {
                                Text(
                                    text = if (isExact) {
                                        stringResource(Res.string.desires_winner_yes)
                                    } else {
                                        stringResource(Res.string.desires_winner_maybe)
                                    },
                                    color = cardAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = if (isRu) winnerCard.titleRu else winnerCard.titleEn,
                                color = OnlySexText,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 30.sp
                            )

                            Text(
                                text = if (isRu) winnerCard.descriptionRu else winnerCard.descriptionEn,
                                color = OnlySexSecondaryText,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )

                            if (combinedPool.size > 1) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    onClick = { currentWinnerIndex = (currentWinnerIndex + 1) % combinedPool.size },
                                    shape = RoundedCornerShape(12.dp),
                                    color = OnlySexBackground,
                                    border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = stringResource(
                                            Res.string.desires_reroll,
                                            (currentWinnerIndex % combinedPool.size) + 1,
                                            combinedPool.size
                                        ),
                                        color = OnlySexText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(combinedPool) { item ->
                            val itemColor = if (item in exactMatches) DesiresPink else DesiresCyan
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = OnlySexSurface,
                                border = BorderStroke(1.dp, itemColor.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isRu) item.titleRu else item.titleEn,
                                        color = OnlySexText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isRu) item.descriptionRu else item.descriptionEn,
                                        color = OnlySexSecondaryText,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (combinedPool.size > 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = { showAllList = !showAllList }) {
                        Text(
                            text = if (showAllList) {
                                stringResource(Res.string.desires_back_single)
                            } else {
                                stringResource(Res.string.desires_view_all, combinedPool.size)
                            },
                            color = DesiresCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ModernGradientButton(
                text = stringResource(Res.string.desires_play_again),
                onClick = onPlayAgain
            )
            ModernGlassButton(
                text = stringResource(Res.string.desires_back_table),
                onClick = onBackToHub
            )
        }
    }
}
