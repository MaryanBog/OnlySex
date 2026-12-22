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
internal fun SwipeDeckView(
    isRu: Boolean,
    playerIndex: Int,
    card: DesireCard,
    nextCard: DesireCard?,
    cardNumber: Int,
    totalCards: Int,
    onVote: (SwipeVote) -> Unit,
    onExit: () -> Unit
) {
    val playerColor = PartnerColors[playerIndex % PartnerColors.size]
    var offsetX by remember(card.id, playerIndex) { mutableStateOf(0f) }
    var offsetY by remember(card.id, playerIndex) { mutableStateOf(0f) }

    val animatedX by animateFloatAsState(targetValue = offsetX)
    val animatedY by animateFloatAsState(targetValue = offsetY)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onExit,
                shape = RoundedCornerShape(12.dp),
                color = OnlySexSurface.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Text(
                    text = "✕",
                    color = OnlySexText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(playerColor))
                Text(
                    text = stringResource(Res.string.desires_partner_num, playerIndex + 1),
                    color = OnlySexText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = OnlySexSurface
            ) {
                Text(
                    text = "$cardNumber / $totalCards",
                    color = playerColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (nextCard != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = OnlySexSurface.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .graphicsLayer {
                            scaleX = 0.94f
                            scaleY = 0.94f
                            translationY = 18f
                        }
                ) {}
            }

            val stampText = when {
                offsetX > 90f -> stringResource(Res.string.desires_stamp_yes)
                offsetX < -90f -> stringResource(Res.string.desires_stamp_no)
                offsetY < -90f -> stringResource(Res.string.desires_stamp_maybe)
                else -> null
            }
            val stampColor = when {
                offsetX > 90f -> DesiresPink
                offsetX < -90f -> Color(0xFF94A3B8)
                offsetY < -90f -> DesiresCyan
                else -> Color.Transparent
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = OnlySexSurface,
                border = BorderStroke(2.dp, if (stampText != null) stampColor else playerColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(animatedX.roundToInt(), animatedY.roundToInt()) }
                    .graphicsLayer {
                        rotationZ = (animatedX / 28f).coerceIn(-15f, 15f)
                    }
                    .pointerInput(card.id, playerIndex) {
                        detectDragGestures(
                            onDragEnd = {
                                when {
                                    offsetX > 140f -> onVote(SwipeVote.YES)
                                    offsetX < -140f -> onVote(SwipeVote.NO)
                                    offsetY < -140f -> onVote(SwipeVote.MAYBE)
                                    else -> {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x
                                offsetY += dragAmount.y
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(playerColor.copy(alpha = 0.16f), OnlySexSurface, Color(0xFF140A10))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = OnlySexBackground,
                        border = BorderStroke(1.dp, playerColor.copy(alpha = 0.4f)),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Text(
                            text = categoryTitle(card.category),
                            color = playerColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    if (stampText != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = stampColor.copy(alpha = 0.2f),
                            border = BorderStroke(2.dp, stampColor),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 48.dp)
                        ) {
                            Text(
                                text = stampText,
                                color = stampColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = if (isRu) card.titleRu else card.titleEn,
                            color = OnlySexText,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 32.sp
                        )
                        Text(
                            text = if (isRu) card.descriptionRu else card.descriptionEn,
                            color = OnlySexSecondaryText,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    }

                    Text(
                        text = stringResource(Res.string.desires_swipe_hint),
                        color = OnlySexSecondaryText.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SwipeActionButton(
                symbol = "✕",
                label = stringResource(Res.string.desires_btn_no),
                color = Color(0xFF94A3B8),
                sizeDp = 64,
                onClick = { onVote(SwipeVote.NO) }
            )
            SwipeActionButton(
                symbol = "★",
                label = stringResource(Res.string.desires_btn_maybe),
                color = DesiresCyan,
                sizeDp = 58,
                onClick = { onVote(SwipeVote.MAYBE) }
            )
            SwipeActionButton(
                symbol = "♥",
                label = stringResource(Res.string.desires_btn_yes),
                color = DesiresPink,
                sizeDp = 64,
                onClick = { onVote(SwipeVote.YES) }
            )
        }
    }
}

@Composable
internal fun SwipeActionButton(
    symbol: String,
    label: String,
    color: Color,
    sizeDp: Int,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = color.copy(alpha = 0.16f),
            border = BorderStroke(2.dp, color),
            modifier = Modifier.size(sizeDp.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = symbol, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(text = label, color = OnlySexSecondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
