package com.onlysex.app.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class AppNavigationTest {
    @Test fun setupBackChain() {
        val chain = listOf(AppScreen.PENALTY_SELECTION, AppScreen.INTENSITY, AppScreen.TOY_SELECTION,
            AppScreen.TOTEM_SELECTION, AppScreen.PLAYER_SETUP, AppScreen.PLAYER_COUNT, AppScreen.HUB)
        chain.zipWithNext().forEach { (from, to) -> assertEquals(to, from.back(2)) }
    }
    @Test fun summaryBackDependsOnPlayerCount() {
        assertEquals(AppScreen.INTENSITY, AppScreen.SETUP_SUMMARY.back(1))
        for (count in 2..3) assertEquals(AppScreen.PENALTY_SELECTION, AppScreen.SETUP_SUMMARY.back(count))
    }
    @Test fun activeGameBackStopsSession() {
        assertEquals(AppScreen.GAME_OVER, AppScreen.GAME.back(2))
        assertEquals(AppScreen.HUB, AppScreen.GAME_OVER.back(2))
    }
    @Test fun moduleEntryBackReturnsToHub() {
        for (screen in listOf(AppScreen.WELCOME, AppScreen.DESIRES, AppScreen.INTIMATE_SIGNALS))
            assertEquals(AppScreen.HUB, screen.back(2))
    }
}
