package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import kotlin.test.*

class SignalIntegrationTest {
    @Test fun allSettingsRoundTrip() {
        val store = mutableMapOf<String, Boolean>()
        fun load() = readSignalSettings { key, fallback -> store[key] ?: fallback }
        assertEquals(SignalSettings(), load())
        for (mask in 0..15) {
            val settings = SignalSettings(mask and 1 != 0, mask and 2 != 0, mask and 4 != 0, mask and 8 != 0)
            writeSignalSettings(settings) { key, value -> store[key] = value }
            assertEquals(settings, load())
            assertEquals(setOf("voice", "vibration", "awake", "dim"), store.keys)
        }
    }

    @Test fun navigationReturnsHomeFromEverySection() {
        for (page in SignalsPage.entries) {
            assertEquals(page, SignalsPage.HOME.open(page))
            assertEquals(SignalsPage.HOME, page.back())
            if (page != SignalsPage.HOME) {
                for (target in SignalsPage.entries) assertEquals(page, page.open(target))
            }
        }
    }

    @Test fun resetClearsEveryStageOfQuestionnaire() {
        val answer = Res.string.signals_004
        var session = SignalSession().start()
        fun checkReset() {
            val fresh = session.reset()
            assertFalse(fresh.started)
            assertFalse(fresh.handover)
            assertFalse(fresh.summaryVisible)
            assertTrue(fresh.summaryEmpty)
            assertEquals(0, fresh.step)
            assertTrue(fresh.choices.isEmpty())
            for (player in 0..1) for (question in 0..2) assertTrue(fresh.summaryAnswer(player, question).isEmpty())
        }
        repeat(6) {
            session = session.toggle(answer, listOf(answer), null)
            checkReset()
            session = session.advance(false)
            checkReset()
            if (session.handover) session = session.confirm()
            checkReset()
        }
        assertTrue(session.summaryVisible)
        assertEquals(setOf(answer), session.summaryAnswer(1, 2))
    }
}
