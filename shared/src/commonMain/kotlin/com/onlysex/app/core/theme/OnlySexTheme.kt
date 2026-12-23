package com.onlysex.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import onlysex.shared.generated.resources.Res
import onlysex.shared.generated.resources.app_bold
import onlysex.shared.generated.resources.app_regular
import onlysex.shared.generated.resources.app_semibold
import org.jetbrains.compose.resources.Font

val OnlySexBackground = Color(0xFF12090F)
val OnlySexSurface = Color(0xFF21131B)
val OnlySexAccent = Color(0xFFFF3D7F)
val OnlySexText = Color(0xFFFFFFFF)
val OnlySexSecondaryText = Color(0xFFD0C0C8)
val OnlySexDanger = Color(0xFFFF1744)

private val OnlySexColorScheme = darkColorScheme(
    primary = OnlySexAccent,
    onPrimary = OnlySexText,
    background = OnlySexBackground,
    onBackground = OnlySexText,
    surface = OnlySexSurface,
    onSurface = OnlySexText,
    error = OnlySexDanger,
    onError = OnlySexText
)

@Composable
fun OnlySexTheme(
    content: @Composable () -> Unit
) {
    val appFontFamily = FontFamily(
        Font(Res.font.app_regular, FontWeight.Normal),
        Font(Res.font.app_regular, FontWeight.Medium),
        Font(Res.font.app_semibold, FontWeight.SemiBold),
        Font(Res.font.app_bold, FontWeight.Bold),
        Font(Res.font.app_bold, FontWeight.ExtraBold)
    )

    val customTypography = Typography(
        displayLarge = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 42.sp),
        headlineLarge = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 35.sp),
        headlineMedium = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
        titleLarge = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        bodyLarge = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp, letterSpacing = 0.2.sp),
        bodyMedium = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
        labelLarge = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.3.sp),
        labelMedium = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.2.sp),
        labelSmall = TextStyle(fontFamily = appFontFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp)
    )

    MaterialTheme(
        colorScheme = OnlySexColorScheme,
        typography = customTypography,
        content = content
    )
}
