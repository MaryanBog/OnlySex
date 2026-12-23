package com.onlysex.app.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.core.localization.AppLanguage
import com.onlysex.app.core.theme.OnlySexAccent
import com.onlysex.app.core.theme.OnlySexBackground
import com.onlysex.app.core.theme.OnlySexSecondaryText
import com.onlysex.app.core.theme.OnlySexText
import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun HubScreen(
    selectedLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenGame: () -> Unit,
    onOpenSecretDesires: () -> Unit,
    onOpenIntimateSignals: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(OnlySexBackground)
    ) {
        val isLandscape = maxWidth > maxHeight

        HexTableBackground(
            lineColor = OnlySexAccent.copy(alpha = 0.08f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 16.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = if (isLandscape) 0.dp else 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "OnlySex",
                        color = OnlySexText,
                        fontSize = if (isLandscape) 26.sp else 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Text(
                        text = stringResource(Res.string.hub_subtitle),
                        color = OnlySexSecondaryText,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        val all = AppLanguage.entries
                        val next = all[(all.indexOf(selectedLanguage) + 1) % all.size]
                        onLanguageChange(next)
                    },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "🌐 ${selectedLanguage.code.uppercase()}",
                        color = OnlySexText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val cardHeight = if (isLandscape) 235.dp else 255.dp

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                ) {
                    TableArtCard(
                        title = "OnlySex",
                        subtitle = stringResource(Res.string.hub_onlysex_subtitle),
                        buttonText = stringResource(Res.string.hub_play),
                        imageRes = Res.drawable.card_onlysex,
                        borderColor = Color(0xFFFF3D7F),
                        onClick = onOpenGame,
                        modifier = Modifier.testTag("hub_onlysex").weight(1f).height(cardHeight)
                    )

                    TableArtCard(
                        title = stringResource(Res.string.hub_desires_title),
                        subtitle = stringResource(Res.string.hub_desires_subtitle),
                        buttonText = stringResource(Res.string.hub_open),
                        imageRes = Res.drawable.card_secret_desires,
                        borderColor = Color(0xFF38BDF8),
                        onClick = onOpenSecretDesires,
                        modifier = Modifier.testTag("hub_desires").weight(1f).height(cardHeight)
                    )

                    TableArtCard(
                        title = stringResource(Res.string.signals_title),
                        subtitle = stringResource(Res.string.signals_106),
                        buttonText = stringResource(Res.string.hub_open),
                        imageRes = Res.drawable.card_edging_duel,
                        borderColor = Color(0xFF5EEAD4),
                        onClick = onOpenIntimateSignals,
                        modifier = Modifier.testTag("hub_signals").weight(1f).height(cardHeight)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                ) {
                    TableArtCard(
                        title = "OnlySex",
                        subtitle = stringResource(Res.string.hub_onlysex_subtitle),
                        buttonText = stringResource(Res.string.hub_play),
                        imageRes = Res.drawable.card_onlysex,
                        borderColor = Color(0xFFFF3D7F),
                        onClick = onOpenGame,
                        modifier = Modifier.testTag("hub_onlysex").weight(1f).height(cardHeight)
                    )

                    TableArtCard(
                        title = stringResource(Res.string.hub_desires_title),
                        subtitle = stringResource(Res.string.hub_desires_subtitle),
                        buttonText = stringResource(Res.string.hub_open),
                        imageRes = Res.drawable.card_secret_desires,
                        borderColor = Color(0xFF38BDF8),
                        onClick = onOpenSecretDesires,
                        modifier = Modifier.testTag("hub_desires").weight(1f).height(cardHeight)
                    )
                }

                TableArtCard(
                    title = stringResource(Res.string.signals_title),
                    subtitle = stringResource(Res.string.signals_106),
                    buttonText = stringResource(Res.string.hub_open),
                    imageRes = Res.drawable.card_edging_duel,
                    borderColor = Color(0xFF5EEAD4),
                    onClick = onOpenIntimateSignals,
                    modifier = Modifier.testTag("hub_signals").widthIn(max = 184.dp).fillMaxWidth().height(cardHeight)
                )
            }
        }
    }
}

@Composable
private fun TableArtCard(
    title: String,
    subtitle: String,
    buttonText: String,
    imageRes: DrawableResource,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A0508),
        border = BorderStroke(2.dp, borderColor),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.38f to Color(0x550A0508),
                            0.62f to Color(0xF00A0508),
                            1.0f to Color(0xFF0A0508)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = OnlySexText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    color = OnlySexSecondaryText,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    color = borderColor.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buttonText,
                        color = OnlySexText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HexTableBackground(lineColor: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = 36.dp.toPx()
        val hexWidth = radius * 2f
        val hexHeight = (sqrt(3.0) * radius).toFloat()
        val horizStep = hexWidth * 0.75f

        val cols = (size.width / horizStep).toInt() + 2
        val rows = (size.height / hexHeight).toInt() + 2

        for (col in 0..cols) {
            for (row in 0..rows) {
                val cx = col * horizStep
                val cy = row * hexHeight + if (col % 2 == 1) hexHeight / 2f else 0f
                val path = Path()
                for (i in 0 until 6) {
                    val angle = (PI / 3.0 * i)
                    val px = cx + radius * cos(angle).toFloat()
                    val py = cy + radius * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = lineColor, style = Stroke(width = 1.dp.toPx()))
            }
        }
    }
}
