package com.onlysex.app.games.onlysex.ui.game

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import onlysex.shared.generated.resources.Res
import onlysex.shared.generated.resources.onlysex_end_session
import onlysex.shared.generated.resources.onlysex_game_over_message
import onlysex.shared.generated.resources.onlysex_game_over_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun GameOverScreen(
    onEndSession: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = stringResource(Res.string.onlysex_game_over_title),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(Res.string.onlysex_game_over_message),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 20.sp,
            lineHeight = 25.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            onClick = onEndSession,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = stringResource(Res.string.onlysex_end_session),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}