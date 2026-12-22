package com.onlysex.app.core.sensor

import androidx.compose.runtime.Composable

@Composable
expect fun ShakeDetector(
    enabled: Boolean,
    onShake: () -> Unit
)