package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import kotlin.test.*

class SignalSessionTest {
    private val a = Res.string.signals_004
    private val b = Res.string.signals_005
    private val options = listOf(a, b)

    @Test fun introAndEmptySubmissionCannotAdvance() {
        val initial = SignalSession()
        assertSame(initial, initial.advance(true))
        assertSame(initial, initial.toggle(a, options, null))
        val started = initial.start()
        assertSame(started, started.advance(false))
        assertSame(started, started.toggle(Res.string.signals_023, options, null))
    }

    @Test fun bothHandoversBlockInputAndHideAnswers() {
        var session = SignalSession().start().toggle(a, options, null).advance(false)
        repeat(2) { session = session.advance(true) }
        assertEquals(3, session.step)
        assertTrue(session.handover)
        assertSame(session, session.advance(true))
        assertSame(session, session.toggle(b, options, null))
        assertTrue(session.summaryAnswer(0, 0).isEmpty())
        session = session.confirm()
        repeat(3) { session = session.advance(true) }
        assertEquals(6, session.step)
        assertTrue(session.handover)
        assertFalse(session.summaryVisible)
        assertTrue(session.summaryAnswer(0, 0).isEmpty())
        session = session.confirm()
        assertTrue(session.summaryVisible)
        assertEquals(setOf(a), session.summaryAnswer(0, 0))
        assertSame(session, session.advance(true))
    }

    @Test fun partnerAnswersStaySeparateAndSkippedChoicesAreDiscarded() {
        var session = SignalSession().start().toggle(a, options, null).advance(false)
        assertTrue(session.choices.isEmpty())
        session = session.toggle(b, options, null).advance(true).advance(true).confirm()
        session = session.toggle(b, options, null).advance(false).advance(true).advance(true).confirm()
        assertEquals(setOf(a), session.summaryAnswer(0, 0))
        assertEquals(setOf(b), session.summaryAnswer(1, 0))
        assertTrue(session.summaryAnswer(0, 1).isEmpty())
        assertTrue(session.summaryAnswer(2, 0).isEmpty())
        assertTrue(session.summaryAnswer(0, 3).isEmpty())
        assertFalse(session.summaryEmpty)
    }

    @Test fun allSkippedAndNewSessionAreEmpty() {
        var session = SignalSession().start()
        repeat(2) { repeat(3) { session = session.advance(true) }; session = session.confirm() }
        assertTrue(session.summaryVisible)
        assertTrue(session.summaryEmpty)
        val fresh = SignalSession()
        assertFalse(fresh.started)
        assertEquals(0, fresh.step)
        assertTrue(fresh.choices.isEmpty())
        assertFalse(fresh.summaryVisible)
    }
}
