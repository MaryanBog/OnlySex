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
internal fun DesiresWelcomeView(
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = DesiresCyan.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, DesiresCyan.copy(alpha = 0.4f))
            ) {
                Text(
                    text = stringResource(Res.string.desires_badge),
                    color = DesiresCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Text(
                text = stringResource(Res.string.hub_desires_title),
                color = OnlySexText,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(Res.string.desires_tagline),
                color = OnlySexSecondaryText,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                HowItWorksStep(
                    number = "1",
                    title = stringResource(Res.string.desires_step1_title),
                    subtitle = stringResource(Res.string.desires_step1_sub),
                    accent = DesiresCyan
                )
                HowItWorksStep(
                    number = "2",
                    title = stringResource(Res.string.desires_step2_title),
                    subtitle = stringResource(Res.string.desires_step2_sub),
                    accent = DesiresViolet
                )
                HowItWorksStep(
                    number = "3",
                    title = stringResource(Res.string.desires_step3_title),
                    subtitle = stringResource(Res.string.desires_step3_sub),
                    accent = DesiresPink
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ModernGradientButton(
                text = stringResource(Res.string.desires_start_btn),
                onClick = onStart
            )
            ModernGlassButton(
                text = stringResource(Res.string.desires_back_table),
                onClick = onBack
            )
        }
    }
}

@Composable
internal fun HowItWorksStep(
    number: String,
    title: String,
    subtitle: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OnlySexSurface.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = OnlySexText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = OnlySexSecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
internal fun DesiresPlayersView(
    playerCount: Int,
    playerGenders: List<Gender>,
    onPlayerCountChange: (Int) -> Unit,
    onGenderCycle: (Int) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(Res.string.desires_step_1_of_2),
                color = DesiresCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(Res.string.desires_who_playing),
                color = OnlySexText,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = stringResource(Res.string.desires_tap_gender),
                color = OnlySexSecondaryText,
                fontSize = 14.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = OnlySexSurface,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(5.dp)) {
                    listOf(2, 3).forEach { count ->
                        val selected = playerCount == count
                        Surface(
                            onClick = { onPlayerCountChange(count) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) DesiresCyan.copy(alpha = 0.22f) else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (selected) DesiresCyan else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(Res.string.desires_players_count, count),
                                color = if (selected) DesiresCyan else OnlySexSecondaryText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until playerCount) {
                    val gender = playerGenders[i]
                    val dotColor = PartnerColors[i]
                    val genderLabel = when (gender) {
                        Gender.MALE -> stringResource(Res.string.desires_gender_man)
                        Gender.FEMALE -> stringResource(Res.string.desires_gender_woman)
                        Gender.NON_BINARY -> stringResource(Res.string.desires_gender_nb)
                    }

                    Surface(
                        onClick = { onGenderCycle(i) },
                        shape = RoundedCornerShape(18.dp),
                        color = OnlySexSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, dotColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(dotColor))
                                Text(
                                    text = stringResource(Res.string.desires_partner_num, i + 1),
                                    color = OnlySexSecondaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = dotColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "$genderLabel  ↻",
                                    color = OnlySexText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ModernGradientButton(
                text = stringResource(Res.string.desires_continue),
                onClick = onContinue
            )
            ModernGlassButton(
                text = stringResource(Res.string.desires_back),
                onClick = onBack
            )
        }
    }
}

@Composable
internal fun DesiresCategoriesView(
    isRu: Boolean,
    playerCount: Int,
    selectedCategories: Set<DesireCategory>,
    onToggleCategory: (DesireCategory) -> Unit,
    onSelectAll: () -> Unit,
    onStartSwiping: () -> Unit,
    onBack: () -> Unit
) {
    val totalPoolCount = remember(selectedCategories, playerCount) {
        DesiresEngine.eligibleCards(selectedCategories, playerCount).size
    }
    val roundCount = totalPoolCount.coerceAtMost(DesiresEngine.ROUND_SIZE)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(Res.string.desires_step_2_of_2),
                    color = DesiresCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(Res.string.desires_deck_vibes),
                    color = OnlySexText,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (selectedCategories.size < DesireCategory.entries.size) {
                    Surface(
                        onClick = onSelectAll,
                        shape = RoundedCornerShape(10.dp),
                        color = OnlySexSurface
                    ) {
                        Text(
                            text = stringResource(Res.string.desires_all),
                            color = OnlySexSecondaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DesiresCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, DesiresCyan.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = stringResource(Res.string.desires_pool_count, roundCount, totalPoolCount),
                        color = DesiresCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        val categories = DesireCategory.entries
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            categories.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { cat ->
                        val checked = cat in selectedCategories
                        val accent = categoryAccent(cat)
                        val countInCat = DesiresEngine.eligibleCards(setOf(cat), playerCount).size

                        Surface(
                            onClick = { onToggleCategory(cat) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (checked) accent.copy(alpha = 0.18f) else OnlySexSurface.copy(alpha = 0.55f),
                            border = BorderStroke(
                                width = if (checked) 1.5.dp else 1.dp,
                                color = if (checked) accent else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = categoryIcon(cat),
                                        color = if (checked) accent else OnlySexSecondaryText.copy(alpha = 0.4f),
                                        fontSize = 18.sp
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = if (checked) accent.copy(alpha = 0.25f) else OnlySexBackground
                                    ) {
                                        Text(
                                            text = if (checked) "✓ $countInCat" else "$countInCat",
                                            color = if (checked) accent else OnlySexSecondaryText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = categoryTitle(cat),
                                        color = OnlySexText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 19.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = categoryTag(cat),
                                        color = OnlySexSecondaryText,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ModernGradientButton(
                text = stringResource(Res.string.desires_start_swiping, roundCount),
                onClick = onStartSwiping
            )
            ModernGlassButton(
                text = stringResource(Res.string.desires_back),
                onClick = onBack
            )
        }
    }
}

@Composable
internal fun PassDeviceView(
    playerIndex: Int,
    gender: Gender,
    onReady: () -> Unit,
    onBack: () -> Unit
) {
    val color = PartnerColors[playerIndex % PartnerColors.size]
    val genderLabel = when (gender) {
        Gender.MALE -> stringResource(Res.string.desires_gender_man)
        Gender.FEMALE -> stringResource(Res.string.desires_gender_woman)
        Gender.NON_BINARY -> stringResource(Res.string.desires_gender_nb)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = OnlySexSurface,
            border = BorderStroke(2.dp, color),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(color))
                Text(
                    text = stringResource(Res.string.desires_pass_phone),
                    color = OnlySexSecondaryText,
                    fontSize = 16.sp
                )
                Text(
                    text = stringResource(Res.string.desires_partner_gender, playerIndex + 1, genderLabel),
                    color = OnlySexText,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(Res.string.desires_pass_hint),
                    color = OnlySexSecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ModernGradientButton(
                text = stringResource(Res.string.desires_ready_btn),
                onClick = onReady,
                colors = listOf(color, DesiresViolet)
            )
            ModernGlassButton(
                text = stringResource(Res.string.desires_back),
                onClick = onBack
            )
        }
    }
}
