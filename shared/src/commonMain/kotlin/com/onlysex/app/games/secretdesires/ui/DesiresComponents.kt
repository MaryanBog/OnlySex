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

internal val DesiresCyan = Color(0xFF38BDF8)
internal val DesiresViolet = Color(0xFFA855F7)
internal val DesiresPink = Color(0xFFFF3D7F)
internal val DesiresGradient = listOf(DesiresCyan, DesiresViolet)

internal val PartnerColors = listOf(
    DesiresCyan,
    DesiresPink,
    DesiresViolet
)

internal fun categoryAccent(category: DesireCategory): Color = when (category) {
    DesireCategory.ROMANCE -> Color(0xFFFF6B9D)
    DesireCategory.ORAL -> DesiresCyan
    DesireCategory.DOMINATION -> Color(0xFFFF1744)
    DesireCategory.BONDAGE -> Color(0xFFF59E0B)
    DesireCategory.BOLD -> Color(0xFF10B981)
    DesireCategory.ROLEPLAY -> DesiresViolet
}

internal fun categoryIcon(category: DesireCategory): String = when (category) {
    DesireCategory.ROMANCE -> "♥"
    DesireCategory.ORAL -> "✦"
    DesireCategory.DOMINATION -> "⚡"
    DesireCategory.BONDAGE -> "◈"
    DesireCategory.BOLD -> "🔥"
    DesireCategory.ROLEPLAY -> "🎭"
}

@Composable
internal fun categoryTag(category: DesireCategory): String = stringResource(when (category) {
    DesireCategory.ROMANCE -> Res.string.desires_category_romance_tag
    DesireCategory.ORAL -> Res.string.desires_category_oral_tag
    DesireCategory.DOMINATION -> Res.string.desires_category_domination_tag
    DesireCategory.BONDAGE -> Res.string.desires_category_bondage_tag
    DesireCategory.BOLD -> Res.string.desires_category_bold_tag
    DesireCategory.ROLEPLAY -> Res.string.desires_category_roleplay_tag
})

@Composable
internal fun categoryTitle(category: DesireCategory): String = stringResource(when (category) {
    DesireCategory.ROMANCE -> Res.string.desires_category_romance_title
    DesireCategory.ORAL -> Res.string.desires_category_oral_title
    DesireCategory.DOMINATION -> Res.string.desires_category_domination_title
    DesireCategory.BONDAGE -> Res.string.desires_category_bondage_title
    DesireCategory.BOLD -> Res.string.desires_category_bold_title
    DesireCategory.ROLEPLAY -> Res.string.desires_category_roleplay_title
})

@Composable
internal fun ModernGradientButton(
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
internal fun ModernGlassButton(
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
