package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import kotlin.test.*

class IntimateSignalsTest {
    @Test fun exclusiveAnswersInBothQuestionnaires() {
        for ((ordinary, exclusive) in listOf(
            listOf(Res.string.signals_018, Res.string.signals_019, Res.string.signals_020, Res.string.signals_021, Res.string.signals_022) to Res.string.signals_023,
            listOf(Res.string.signals_078, Res.string.signals_079, Res.string.signals_080, Res.string.signals_081, Res.string.signals_082, Res.string.signals_083) to Res.string.signals_084
        )) {
            for (mask in 0 until (1 shl ordinary.size)) {
                val selected = ordinary.filterIndexed { i, _ -> mask and (1 shl i) != 0 }.toSet()
                assertEquals(setOf(exclusive), toggleSignalAnswer(selected, exclusive, exclusive))
                for (option in ordinary) {
                    assertEquals(setOf(option), toggleSignalAnswer(setOf(exclusive), option, exclusive))
                    assertEquals(if (option in selected) selected - option else selected + option,
                        toggleSignalAnswer(selected, option, exclusive))
                }
            }
            assertTrue(toggleSignalAnswer(setOf(exclusive), exclusive, exclusive).isEmpty())
        }
    }

    @Test fun ordinaryAnswersCanBeCombinedAndRemoved() {
        val a = Res.string.signals_004
        val b = Res.string.signals_005
        assertEquals(setOf(a, b), toggleSignalAnswer(setOf(a), b, null))
        assertEquals(setOf(b), toggleSignalAnswer(setOf(a, b), a, null))
    }

    @Test fun beforeAdvicePrioritizesBoundaries() {
        assertEquals(Res.string.signals_039, beforeAdvice(setOf(Res.string.signals_022, Res.string.signals_019), setOf(Res.string.signals_008)))
        for (limit in listOf(Res.string.signals_018, Res.string.signals_019))
            assertEquals(Res.string.signals_040, beforeAdvice(setOf(limit), emptySet()))
        for (mood in listOf(Res.string.signals_008, Res.string.signals_009))
            assertEquals(Res.string.signals_040, beforeAdvice(emptySet(), setOf(mood)))
        for (limit in listOf(Res.string.signals_020, Res.string.signals_021))
            assertEquals(Res.string.signals_041, beforeAdvice(setOf(limit), emptySet()))
        assertEquals(Res.string.signals_summary_talk, beforeAdvice(emptySet(), emptySet()))
    }

    @Test fun afterAdvicePrioritizesDiscomfort() {
        assertEquals(Res.string.signals_091, afterAdvice(true, false))
        assertEquals(Res.string.signals_091, afterAdvice(true, true))
        assertEquals(Res.string.signals_092, afterAdvice(false, true))
        assertEquals(Res.string.signals_093, afterAdvice(false, false))
    }

    @Test fun defaultSettingsAndPersistenceCallback() {
        val defaults = SignalSettings()
        assertFalse(defaults.voice)
        assertFalse(defaults.vibration)
        assertTrue(defaults.awake)
        assertTrue(defaults.dim)
        val saved = mutableListOf<SignalSettings>()
        val controls = SignalControls(defaults, { saved.add(it) }, {}, {}, {})
        val changed = defaults.copy(voice = true, vibration = true, awake = false, dim = false)
        controls.update(changed)
        assertEquals(changed, controls.settings)
        assertEquals(listOf(changed), saved)
    }

    @Test fun signalDeliveryRespectsSettingsAndCapabilities() {
        for (voice in listOf(false, true)) for (ready in listOf(false, true))
            for (voiceSupported in listOf(false, true)) for (vibration in listOf(false, true))
                for (vibrationSupported in listOf(false, true)) {
                    val events = mutableListOf<String>()
                    val controls = SignalControls(SignalSettings(voice, vibration), {},
                        { events.add(it) }, { events.add("vibrate") }, { events.add("stop") },
                        voiceSupported, vibrationSupported)
                    controls.voiceReady = ready
                    controls.send("message")
                    val expected = mutableListOf("stop")
                    if (voice && ready && voiceSupported) expected.add("message")
                    if (vibration && vibrationSupported) expected.add("vibrate")
                    assertEquals(expected, events)
                }
    }

    @Test fun disablingVoiceStopsPlayback() {
        var stops = 0
        val controls = SignalControls(SignalSettings(voice = true), {}, {}, {}, { stops++ })
        controls.update(SignalSettings(voice = false))
        assertEquals(1, stops)
    }
}
