package com.onlysex.app.navigation

import androidx.compose.runtime.*
import com.onlysex.app.games.edgingduel.engine.DuelPlayerInfo
import com.onlysex.app.games.edgingduel.model.DuelSettings
import com.onlysex.app.games.edgingduel.ui.DuelGameScreen
import com.onlysex.app.games.edgingduel.ui.DuelSetupScreen
import com.onlysex.app.core.localization.AppLanguage
import com.onlysex.app.core.localization.LocalAppLanguage
import com.onlysex.app.core.localization.LocalAppLocale
import com.onlysex.app.core.localization.customAppLocale
import com.onlysex.app.games.onlysex.model.Player
import com.onlysex.app.games.secretdesires.ui.DesiresScreen
import com.onlysex.app.games.onlysex.ui.game.GameOverScreen
import com.onlysex.app.games.onlysex.ui.game.GameScreen
import com.onlysex.app.hub.HubScreen
import com.onlysex.app.games.onlysex.ui.intensity.IntensityScreen
import com.onlysex.app.games.onlysex.ui.penalty.PenaltySelectionScreen
import com.onlysex.app.games.onlysex.ui.playercount.PlayerCountScreen
import com.onlysex.app.games.onlysex.ui.players.PlayerSetupScreen
import com.onlysex.app.games.onlysex.ui.summary.SetupSummaryScreen
import com.onlysex.app.games.onlysex.ui.totems.TotemSelectionScreen
import com.onlysex.app.games.onlysex.ui.toys.ToySelectionScreen
import com.onlysex.app.games.onlysex.ui.welcome.WelcomeScreen

private enum class AppScreen {
    HUB,
    WELCOME,
    PLAYER_COUNT,
    PLAYER_SETUP,
    TOTEM_SELECTION,
    TOY_SELECTION,
    INTENSITY,
    PENALTY_SELECTION,
    SETUP_SUMMARY,
    GAME,
    GAME_OVER,
    DESIRES,
    EDGING_DUEL,
    EDGING_DUEL_GAME
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf(AppScreen.HUB) }

    val currentLanguageCode = customAppLocale ?: LocalAppLocale.current.substringBefore('-')
    val selectedLanguage = AppLanguage.entries.firstOrNull { it.code == currentLanguageCode } ?: AppLanguage.ENGLISH

    LaunchedEffect(selectedLanguage) {
        if (customAppLocale == null) {
            customAppLocale = selectedLanguage.code
        }
    }

    var selectedPlayerCount by remember { mutableStateOf(2) }
    var players by remember { mutableStateOf<List<Player>>(emptyList()) }
    var selectedToyIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedIntensityLevel by remember { mutableStateOf(1) }
    var duelSettings by remember { mutableStateOf(DuelSettings()) }
    var duelPlayers by remember { mutableStateOf<List<DuelPlayerInfo>>(emptyList()) }

    CompositionLocalProvider(LocalAppLanguage provides selectedLanguage) {
        when (currentScreen) {
            AppScreen.HUB -> {
                HubScreen(
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = { language -> customAppLocale = language.code },
                    onOpenGame = { currentScreen = AppScreen.WELCOME },
                    onOpenSecretDesires = { currentScreen = AppScreen.DESIRES },
                    onOpenEdgingDuel = { currentScreen = AppScreen.EDGING_DUEL }
                )
            }

            AppScreen.WELCOME -> {
                WelcomeScreen(
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = { language -> customAppLocale = language.code },
                    onStartGame = { currentScreen = AppScreen.PLAYER_COUNT },
                    onBackToHub = { currentScreen = AppScreen.HUB }
                )
            }

            AppScreen.PLAYER_COUNT -> {
                PlayerCountScreen(
                    onPlayerCountSelected = { playerCount ->
                        selectedPlayerCount = playerCount
                        currentScreen = AppScreen.PLAYER_SETUP
                    },
                    onBack = { currentScreen = AppScreen.HUB }
                )
            }

            AppScreen.PLAYER_SETUP -> {
                PlayerSetupScreen(
                    playerCount = selectedPlayerCount,
                    onContinue = { configuredPlayers ->
                        players = configuredPlayers
                        currentScreen = AppScreen.TOTEM_SELECTION
                    },
                    onBack = { currentScreen = AppScreen.PLAYER_COUNT }
                )
            }

            AppScreen.TOTEM_SELECTION -> {
                TotemSelectionScreen(
                    players = players,
                    onContinue = { configuredPlayers ->
                        players = configuredPlayers
                        currentScreen = AppScreen.TOY_SELECTION
                    },
                    onBack = { currentScreen = AppScreen.PLAYER_SETUP }
                )
            }

            AppScreen.TOY_SELECTION -> {
                ToySelectionScreen(
                    playerCount = selectedPlayerCount,
                    onContinue = { toyIds ->
                        selectedToyIds = toyIds
                        currentScreen = AppScreen.INTENSITY
                    },
                    onBack = { currentScreen = AppScreen.TOTEM_SELECTION }
                )
            }

            AppScreen.INTENSITY -> {
                IntensityScreen(
                    onContinue = { level ->
                        selectedIntensityLevel = level
                        currentScreen = if (selectedPlayerCount == 1) AppScreen.SETUP_SUMMARY else AppScreen.PENALTY_SELECTION
                    },
                    onBack = { currentScreen = AppScreen.TOY_SELECTION }
                )
            }

            AppScreen.PENALTY_SELECTION -> {
                PenaltySelectionScreen(
                    players = players,
                    intensityLevel = selectedIntensityLevel,
                    availableToyIds = selectedToyIds,
                    onContinue = { configuredPlayers ->
                        players = configuredPlayers
                        currentScreen = AppScreen.SETUP_SUMMARY
                    },
                    onBack = { currentScreen = AppScreen.INTENSITY }
                )
            }

            AppScreen.SETUP_SUMMARY -> {
                SetupSummaryScreen(
                    players = players,
                    intensityLevel = selectedIntensityLevel,
                    selectedToyIds = selectedToyIds,
                    onStartGame = { currentScreen = AppScreen.GAME },
                    onBack = {
                        currentScreen = if (selectedPlayerCount == 1) AppScreen.INTENSITY else AppScreen.PENALTY_SELECTION
                    }
                )
            }

            AppScreen.GAME -> {
                GameScreen(
                    players = players,
                    availableToyIds = selectedToyIds,
                    intensityLevel = selectedIntensityLevel,
                    onStop = { currentScreen = AppScreen.GAME_OVER }
                )
            }

            AppScreen.GAME_OVER -> {
                GameOverScreen(
                    onEndSession = {
                        players = emptyList()
                        selectedToyIds = emptySet()
                        selectedIntensityLevel = 1
                        selectedPlayerCount = 2
                        currentScreen = AppScreen.HUB
                    }
                )
            }

            AppScreen.EDGING_DUEL -> DuelSetupScreen(
                onStartGame = { settings, playersList ->
                    duelSettings = settings
                    duelPlayers = playersList
                    currentScreen = AppScreen.EDGING_DUEL_GAME
                },
                onBackToHub = { currentScreen = AppScreen.HUB }
            )

            AppScreen.EDGING_DUEL_GAME -> DuelGameScreen(
                settings = duelSettings,
                players = duelPlayers,
                onBackToSetup = { currentScreen = AppScreen.EDGING_DUEL },
                onExitAndClear = {
                    duelSettings = DuelSettings()
                    duelPlayers = emptyList()
                    currentScreen = AppScreen.HUB
                }
            )

            AppScreen.DESIRES -> {
                DesiresScreen(
                    selectedLanguage = selectedLanguage,
                    onBackToHub = { currentScreen = AppScreen.HUB }
                )
            }
        }
    }
}
