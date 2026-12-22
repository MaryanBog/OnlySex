package com.onlysex.app.ui.screens.desires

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
import com.onlysex.app.localization.AppLanguage
import com.onlysex.app.model.DefaultDesireDeck
import com.onlysex.app.model.DesireCard
import com.onlysex.app.model.DesireCategory
import com.onlysex.app.model.Gender
import com.onlysex.app.ui.theme.OnlySexBackground
import com.onlysex.app.ui.theme.OnlySexSecondaryText
import com.onlysex.app.ui.theme.OnlySexSurface
import com.onlysex.app.ui.theme.OnlySexText
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val DesiresCyan = Color(0xFF38BDF8)
private val DesiresViolet = Color(0xFFA855F7)
private val DesiresPink = Color(0xFFFF3D7F)
private val DesiresGradient = listOf(DesiresCyan, DesiresViolet)

private enum class DesiresPhase {
    WELCOME,
    PLAYERS,
    CATEGORIES,
    PASS_DEVICE,
    SWIPING,
    RESULTS
}

enum class SwipeVote {
    NO, MAYBE, YES
}

private val PartnerColors = listOf(
    DesiresCyan,
    DesiresPink,
    DesiresViolet
)

private fun categoryAccent(category: DesireCategory): Color = when (category) {
    DesireCategory.ROMANCE -> Color(0xFFFF6B9D)
    DesireCategory.ORAL -> DesiresCyan
    DesireCategory.DOMINATION -> Color(0xFFFF1744)
    DesireCategory.BONDAGE -> Color(0xFFF59E0B)
    DesireCategory.BOLD -> Color(0xFF10B981)
    DesireCategory.ROLEPLAY -> DesiresViolet
}

private fun categoryIcon(category: DesireCategory): String = when (category) {
    DesireCategory.ROMANCE -> "♥"
    DesireCategory.ORAL -> "✦"
    DesireCategory.DOMINATION -> "⚡"
    DesireCategory.BONDAGE -> "◈"
    DesireCategory.BOLD -> "🔥"
    DesireCategory.ROLEPLAY -> "🎭"
}

private fun categoryTag(category: DesireCategory, isRu: Boolean): String = when (category) {
    DesireCategory.ROMANCE -> if (isRu) "Массаж, поцелуи, контакт" else "Massage, kisses & touch"
    DesireCategory.ORAL -> if (isRu) "Ласки, контраст и 69" else "Oral play, edging & 69"
    DesireCategory.DOMINATION -> if (isRu) "Власть, приказы и контроль" else "Authority, orders & control"
    DesireCategory.BONDAGE -> if (isRu) "Повязка, фиксация, игрушки" else "Restraints, blindfold & toys"
    DesireCategory.BOLD -> if (isRu) "Анал, зеркало и вне спальни" else "Anal, mirror & bold places"
    DesireCategory.ROLEPLAY -> if (isRu) "Сценарии, видео и слова" else "Scenarios, filming & dirty talk"
}

@Composable
fun DesiresScreen(
    selectedLanguage: AppLanguage,
    onBackToHub: () -> Unit
) {
    val isRu = selectedLanguage == AppLanguage.RUSSIAN

    var phase by remember { mutableStateOf(DesiresPhase.WELCOME) }
    var playerCount by remember { mutableStateOf(2) }
    var playerGenders by remember { mutableStateOf(listOf(Gender.MALE, Gender.FEMALE, Gender.NON_BINARY)) }
    var selectedCategories by remember { mutableStateOf(DesireCategory.entries.toSet()) }

    var activeDeck by remember { mutableStateOf<List<DesireCard>>(emptyList()) }
    var currentPlayerIndex by remember { mutableStateOf(0) }
    var currentCardIndex by remember { mutableStateOf(0) }

    var allVotes by remember { mutableStateOf<Map<Int, Map<String, SwipeVote>>>(emptyMap()) }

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
                        onStart = { phase = DesiresPhase.PLAYERS },
                        onBack = onBackToHub
                    )
                }

                DesiresPhase.PLAYERS -> {
                    DesiresPlayersView(
                        playerCount = playerCount,
                        playerGenders = playerGenders,
                        onPlayerCountChange = { playerCount = it },
                        onGenderCycle = { idx ->
                            val all = Gender.entries
                            val next = all[(all.indexOf(playerGenders[idx]) + 1) % all.size]
                            playerGenders = playerGenders.toMutableList().apply { set(idx, next) }
                        },
                        onContinue = { phase = DesiresPhase.CATEGORIES },
                        onBack = { phase = DesiresPhase.WELCOME }
                    )
                }

                DesiresPhase.CATEGORIES -> {
                    DesiresCategoriesView(
                        isRu = isRu,
                        playerCount = playerCount,
                        selectedCategories = selectedCategories,
                        onToggleCategory = { cat ->
                            selectedCategories = if (cat in selectedCategories) {
                                if (selectedCategories.size > 1) selectedCategories - cat else selectedCategories
                            } else {
                                selectedCategories + cat
                            }
                        },
                        onSelectAll = {
                            selectedCategories = DesireCategory.entries.toSet()
                        },
                        onStartSwiping = {
                            activeDeck = DefaultDesireDeck.filter { card ->
                                card.category in selectedCategories && (playerCount == 2 || card.supportsTrio)
                            }.shuffled().take(15)
                            currentPlayerIndex = 0
                            currentCardIndex = 0
                            allVotes = emptyMap()
                            phase = DesiresPhase.PASS_DEVICE
                        },
                        onBack = { phase = DesiresPhase.PLAYERS }
                    )
                }

                DesiresPhase.PASS_DEVICE -> {
                    PassDeviceView(
                        playerIndex = currentPlayerIndex,
                        gender = playerGenders[currentPlayerIndex],
                        onReady = {
                            currentCardIndex = 0
                            phase = DesiresPhase.SWIPING
                        },
                        onBack = { phase = DesiresPhase.CATEGORIES }
                    )
                }

                DesiresPhase.SWIPING -> {
                    val card = activeDeck.getOrNull(currentCardIndex)
                    if (card == null) {
                        if (currentPlayerIndex + 1 < playerCount) {
                            currentPlayerIndex += 1
                            phase = DesiresPhase.PASS_DEVICE
                        } else {
                            phase = DesiresPhase.RESULTS
                        }
                    } else {
                        SwipeDeckView(
                            isRu = isRu,
                            playerIndex = currentPlayerIndex,
                            card = card,
                            nextCard = activeDeck.getOrNull(currentCardIndex + 1),
                            cardNumber = currentCardIndex + 1,
                            totalCards = activeDeck.size,
                            onVote = { vote ->
                                val playerMap = allVotes[currentPlayerIndex].orEmpty() + (card.id to vote)
                                allVotes = allVotes + (currentPlayerIndex to playerMap)
                                if (currentCardIndex + 1 < activeDeck.size) {
                                    currentCardIndex += 1
                                } else if (currentPlayerIndex + 1 < playerCount) {
                                    currentPlayerIndex += 1
                                    phase = DesiresPhase.PASS_DEVICE
                                } else {
                                    phase = DesiresPhase.RESULTS
                                }
                            },
                            onExit = { phase = DesiresPhase.CATEGORIES }
                        )
                    }
                }

                DesiresPhase.RESULTS -> {
                    MatchesResultView(
                        isRu = isRu,
                        deck = activeDeck,
                        playerCount = playerCount,
                        allVotes = allVotes,
                        onPlayAgain = { phase = DesiresPhase.CATEGORIES },
                        onBackToHub = onBackToHub
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernGradientButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color> = DesiresGradient,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = colors.first().copy(alpha = 0.45f),
                spotColor = colors.last().copy(alpha = 0.45f)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(colors)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color(0xFF07050A),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun ModernGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = OnlySexSurface.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = OnlySexText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DesiresWelcomeView(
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
private fun HowItWorksStep(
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
private fun DesiresPlayersView(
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
private fun DesiresCategoriesView(
    isRu: Boolean,
    playerCount: Int,
    selectedCategories: Set<DesireCategory>,
    onToggleCategory: (DesireCategory) -> Unit,
    onSelectAll: () -> Unit,
    onStartSwiping: () -> Unit,
    onBack: () -> Unit
) {
    val totalPoolCount = remember(selectedCategories, playerCount) {
        DefaultDesireDeck.count { it.category in selectedCategories && (playerCount == 2 || it.supportsTrio) }
    }
    val roundCount = totalPoolCount.coerceAtMost(15)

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
                        val countInCat = DefaultDesireDeck.count {
                            it.category == cat && (playerCount == 2 || it.supportsTrio)
                        }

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
                                        text = if (isRu) cat.titleRu else cat.titleEn,
                                        color = OnlySexText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 19.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = categoryTag(cat, isRu),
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
private fun PassDeviceView(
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

@Composable
private fun SwipeDeckView(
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
                            text = if (isRu) card.category.titleRu else card.category.titleEn,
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
private fun SwipeActionButton(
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

@Composable
private fun MatchesResultView(
    isRu: Boolean,
    deck: List<DesireCard>,
    playerCount: Int,
    allVotes: Map<Int, Map<String, SwipeVote>>,
    onPlayAgain: () -> Unit,
    onBackToHub: () -> Unit
) {
    val exactMatches = remember(deck, allVotes) {
        deck.filter { card ->
            (0 until playerCount).all { p -> allVotes[p]?.get(card.id) == SwipeVote.YES }
        }
    }
    val maybeMatches = remember(deck, allVotes) {
        deck.filter { card ->
            card !in exactMatches && (0 until playerCount).all { p ->
                val v = allVotes[p]?.get(card.id)
                v == SwipeVote.YES || v == SwipeVote.MAYBE
            }
        }
    }

    val combinedPool = remember(exactMatches, maybeMatches) {
        exactMatches.ifEmpty { maybeMatches }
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
