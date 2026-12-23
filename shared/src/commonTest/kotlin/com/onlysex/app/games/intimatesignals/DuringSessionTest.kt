package com.onlysex.app.games.intimatesignals

import kotlin.test.*

class DuringSessionTest {
    private val events = mutableListOf<String>()
    private val controls = SignalControls(SignalSettings(voice = true, vibration = true), {},
        { events.add(it) }, { events.add("vibrate") }, { events.add("stop") }).apply { voiceReady = true }

    @Test fun allOrdinarySignalsCanBeDisplayedAndDismissed() {
        val session = DuringSession(controls)
        for (signal in Signal.entries.filter { it != Signal.STOP && it != Signal.PAUSE }) {
            events.clear()
            session.send(signal, signal.name)
            assertEquals(signal, session.selected)
            assertEquals(listOf("stop", signal.name, "vibrate"), events)
            session.resume()
            assertNull(session.selected)
            assertEquals("stop", events.last())
        }
    }

    @Test fun pauseCanResumeButStopCannot() {
        val session = DuringSession(controls)
        session.send(Signal.PAUSE, "pause")
        assertEquals(Signal.PAUSE, session.selected)
        session.resume()
        assertNull(session.selected)
        session.send(Signal.STOP, "stop message")
        val delivered = events.toList()
        session.resume()
        for (signal in Signal.entries) session.send(signal, signal.name)
        assertEquals(Signal.STOP, session.selected)
        assertEquals(delivered, events)
    }

    @Test fun stopReleasesScreenEffectsAndFinishStopsVoice() {
        val session = DuringSession(controls)
        assertTrue(session.keepAwake)
        assertTrue(session.dim)
        session.send(Signal.STOP, "stop message")
        assertFalse(session.keepAwake)
        assertFalse(session.dim)
        var finished = false
        session.finish { finished = true; assertEquals("stop", events.last()) }
        assertTrue(finished)
        assertNull(DuringSession(controls).selected)
    }

    @Test fun screenEffectsRespectSettingsAndCapabilities() {
        val session = DuringSession(controls)
        controls.update(controls.settings.copy(awake = false, dim = false))
        assertFalse(session.keepAwake)
        assertFalse(session.dim)
        val unsupported = SignalControls(SignalSettings(), {}, {}, {}, {}, dimSupported = false)
        assertFalse(DuringSession(unsupported).dim)
    }
    @Test fun feedbackDistinguishesPauseAndStop() {
        val feedback = mutableListOf<SignalFeedback>()
        val controls = SignalControls(SignalSettings(), {}, {}, { feedback.add(it) }, {})
        val session = DuringSession(controls)
        session.send(Signal.LIKE, "like")
        session.resume()
        session.send(Signal.PAUSE, "pause")
        session.send(Signal.STOP, "stop")
        assertEquals(listOf(SignalFeedback.NORMAL, SignalFeedback.PAUSE, SignalFeedback.STOP), feedback)
    }
}
