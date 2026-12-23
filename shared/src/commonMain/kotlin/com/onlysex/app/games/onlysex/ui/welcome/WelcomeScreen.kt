package com.onlysex.app.games.onlysex.ui.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlysex.app.core.localization.AppLanguage
import com.onlysex.app.games.onlysex.ui.*
import com.onlysex.app.games.intimatesignals.SignalGlyph
import com.onlysex.app.games.intimatesignals.SignalIcon
import onlysex.shared.generated.resources.Res
import onlysex.shared.generated.resources.common_back
import onlysex.shared.generated.resources.onlysex_start_game
import onlysex.shared.generated.resources.onlysex_welcome_tagline
import org.jetbrains.compose.resources.stringResource

@Composable
fun WelcomeScreen(
    onStartGame: () -> Unit,
    onBackToHub: () -> Unit = {},
    selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    onLanguageChange: (AppLanguage) -> Unit = {}
) {
    var languageMenuExpanded by remember {
        mutableStateOf(false)
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(ModuleBackground).safeDrawingPadding()) {
    val wide = maxWidth > maxHeight && maxWidth >= 520.dp
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(if (wide) 8.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (wide) 6.dp else 16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBackToHub) {
                SignalIcon(SignalGlyph.BACK, ModuleAccent, Modifier.size(20.dp))
                Text(stringResource(Res.string.common_back), color = ModuleAccent)
            }
            Spacer(Modifier.weight(1f))
            Box {
                TextButton(onClick = { languageMenuExpanded = true }) {
                    Text(selectedLanguage.code.uppercase(), color = ModuleAccent)
                }
                DropdownMenu(expanded = languageMenuExpanded, onDismissRequest = { languageMenuExpanded = false }) {
                    AppLanguage.entries.forEach { language ->
                        DropdownMenuItem(text = { Text(language.displayName) }, onClick = {
                            languageMenuExpanded = false
                            onLanguageChange(language)
                        })
                    }
                }
            }
        }
        if (!wide) SignalIcon(SignalGlyph.HEART, ModuleAccent, Modifier.size(48.dp))
        Text("OnlySex", color = ModuleText, fontSize = 28.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
        Surface(onClick = onStartGame, modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            color = ModuleSurface, shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SignalIcon(SignalGlyph.PULSE, ModuleAccent, Modifier.size(36.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(Res.string.onlysex_start_game), color = ModuleAccent,
                        fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(Res.string.onlysex_welcome_tagline), color = ModuleSecondary,
                        fontSize = 14.sp, lineHeight = 20.sp)
                }
                SignalIcon(SignalGlyph.NEXT, ModuleAccent, Modifier.size(24.dp))
            }
        }
    }
}
}
