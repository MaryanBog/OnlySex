package com.onlysex.app.games.onlysex.ui

import com.onlysex.app.core.theme.ModuleCanvas
import com.onlysex.app.core.theme.ModuleCardRadius
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val ModuleBackground = ModuleCanvas
internal val ModuleSurface = Color(0xFF32252D)
internal val ModuleSelected = Color(0xFF654354)
internal val ModuleAccent = Color(0xFFE6A2BA)
internal val ModuleText = Color(0xFFF7EEF2)
internal val ModuleSecondary = Color(0xFFD1BFC8)
internal val ModuleOnAccent = Color(0xFF291820)

@Composable
internal fun OnlySexModuleTheme(enabled: Boolean, content: @Composable () -> Unit) {
    if (!enabled) {
        content()
        return
    }
    val shape = RoundedCornerShape(ModuleCardRadius)
    val scheme = MaterialTheme.colorScheme.copy(
        primary = ModuleAccent, onPrimary = ModuleOnAccent,
        secondary = ModuleSecondary, onSecondary = ModuleBackground,
        background = ModuleBackground, onBackground = ModuleText,
        surface = ModuleSurface, onSurface = ModuleText,
        surfaceVariant = ModuleSurface, onSurfaceVariant = ModuleSecondary,
        outline = Color(0xFF987687), outlineVariant = ModuleSelected,
        error = Color(0xFF812B3D), onError = Color.White
    )
    MaterialTheme(colorScheme = scheme, shapes = Shapes(
        extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
        medium = shape, large = shape, extraLarge = shape
    )) {
        Surface(Modifier.fillMaxSize(), color = ModuleBackground, content = content)
    }
}
