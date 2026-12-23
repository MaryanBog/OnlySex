package com.onlysex.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal expect fun SystemBack(enabled: Boolean, onBack: () -> Unit)

internal expect fun Modifier.uiTestResourceIds(): Modifier
