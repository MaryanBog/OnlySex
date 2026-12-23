package com.onlysex.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal actual fun SystemBack(enabled: Boolean, onBack: () -> Unit) {
    // iOS has no Android system Back button.
}

internal actual fun Modifier.uiTestResourceIds(): Modifier = this
