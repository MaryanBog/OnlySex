package com.onlysex.app.games.secretdesires.ui

import com.onlysex.app.core.theme.ModuleCanvas
import com.onlysex.app.core.theme.ModuleCardRadius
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
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

internal val DesiresBackground = ModuleCanvas
internal val DesiresSurface = Color(0xFF292735)
internal val DesiresText = Color(0xFFF3EFF8)
internal val DesiresSecondaryText = Color(0xFFC9C3D3)
internal val DesiresOutline = Color(0xFF9385AC)
internal val DesiresCyan = Color(0xFFA8C8E8)
internal val DesiresViolet = Color(0xFFC4B1E8)
internal val DesiresPink = Color(0xFFE6A2BA)


internal val PartnerColors = listOf(
    DesiresCyan,
    DesiresPink,
    DesiresViolet
)

internal fun categoryAccent(category: DesireCategory): Color = when (category) {
    DesireCategory.ROMANCE -> Color(0xFFE6A2BA)
    DesireCategory.ORAL -> DesiresCyan
    DesireCategory.DOMINATION -> Color(0xFFE7A0A0)
    DesireCategory.BONDAGE -> Color(0xFFE5BB79)
    DesireCategory.BOLD -> Color(0xFF91C9B5)
    DesireCategory.ROLEPLAY -> DesiresViolet
}

internal fun categoryIcon(category: DesireCategory): String = when (category) {
    DesireCategory.ROMANCE -> "♡"
    DesireCategory.ORAL -> "✦"
    DesireCategory.DOMINATION -> "⚡"
    DesireCategory.BONDAGE -> "◈"
    DesireCategory.BOLD -> "◇"
    DesireCategory.ROLEPLAY -> "◎"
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
internal fun DesiresPrimaryButton(
    text: String,
    onClick: () -> Unit,
    accent: Color = DesiresViolet,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(ModuleCardRadius),
        color = accent,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = DesiresBackground,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun DesiresSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(ModuleCardRadius),
        color = DesiresSurface.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = DesiresText,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
