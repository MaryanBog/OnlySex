package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import kotlin.test.*

class SignalResultTest {
    private fun completed(vararg answers: Set<StringResource>): SignalSession {
        var session = SignalSession().start()
        repeat(6) { index ->
            val options = answers.getOrElse(index) { emptySet() }
            options.forEach { session = session.toggle(it, options.toList(), null) }
            session = session.advance(options.isEmpty())
            if (session.handover) session = session.confirm()
        }
        return session
    }

    @Test fun noAnswersDoNotInventResults() {
        assertEquals(listOf(Res.string.signals_result_empty), beforeResult(completed()))
        assertEquals(listOf(Res.string.signals_result_empty), afterResult(completed()))
    }

    @Test fun sharedWishesProduceActionableAdviceAndLimitsOverrideNovelty() {
        val wishes = setOf(Res.string.signals_012, Res.string.signals_014)
        val result = beforeResult(completed(emptySet(), wishes, setOf(Res.string.signals_022, Res.string.signals_020), emptySet(), wishes, setOf(Res.string.signals_023)))
        assertTrue(Res.string.signals_result_talk in result)
        assertTrue(Res.string.signals_result_physical in result)
        assertFalse(Res.string.signals_result_new in result)
        assertFalse(Res.string.signals_012 in result)
    }

    @Test fun unilateralWishesAreNotDisclosed() {
        val result = beforeResult(completed(emptySet(), setOf(Res.string.signals_012)))
        assertFalse(Res.string.signals_result_talk in result)
        assertTrue(Res.string.signals_result_unknown in result)
    }

    @Test fun afterUsesSharedExperienceAndFuturePreferences() {
        val result = afterResult(completed(setOf(Res.string.signals_066), setOf(Res.string.signals_074), setOf(Res.string.signals_079), setOf(Res.string.signals_066), setOf(Res.string.signals_074), setOf(Res.string.signals_079)))
        assertTrue(Res.string.signals_result_trust in result)
        assertTrue(Res.string.signals_result_communicate in result)
    }

    @Test fun discomfortOverridesPositiveAdvice() {
        assertEquals(listOf(Res.string.signals_result_care), afterResult(completed(setOf(Res.string.signals_070))))
    }
    @Test fun physicalPreferenceRequiresBothAndKnownBoundaries() {
        val wish = setOf(Res.string.signals_013)
        val clear = setOf(Res.string.signals_023)
        val blocked = setOf(Res.string.signals_022)
        assertTrue(Res.string.signals_result_connect in beforeResult(completed(emptySet(), wish, clear, emptySet(), wish, clear)))
        assertFalse(Res.string.signals_result_connect in beforeResult(completed(emptySet(), wish, clear, emptySet(), wish, blocked)))
        assertFalse(Res.string.signals_result_connect in beforeResult(completed(emptySet(), wish, clear, emptySet(), wish)))
        assertFalse(Res.string.signals_result_connect in beforeResult(completed(emptySet(), wish, clear, emptySet(), emptySet(), clear)))
    }

    @Test fun uncertaintyOverridesPhysicalPlan() {
        val wish = setOf(Res.string.signals_013)
        val clear = setOf(Res.string.signals_023)
        val result = beforeResult(completed(setOf(Res.string.signals_009), wish, clear, emptySet(), wish, clear))
        assertFalse(Res.string.signals_result_connect in result)
        assertTrue(Res.string.signals_result_slow in result)
    }

    @Test fun afterDoesNotClaimSharedSatisfactionFromOneAnswer() {
        val result = afterResult(completed(setOf(Res.string.signals_066)))
        assertFalse(Res.string.signals_result_positive in result)
        assertTrue(Res.string.signals_result_after_missing in result)
    }

    @Test fun afterDifferentPreferencesKeepSharedAdviceWithoutRevealingIndividualChoices() {
        val result = afterResult(completed(emptySet(), emptySet(), setOf(Res.string.signals_080, Res.string.signals_081), emptySet(), emptySet(), setOf(Res.string.signals_080, Res.string.signals_082)))
        assertTrue(Res.string.signals_result_moretime in result)
        assertTrue(Res.string.signals_result_after_different in result)
        assertFalse(Res.string.signals_result_variety in result)
        assertFalse(Res.string.signals_result_spontaneous in result)
    }

    @Test fun afterSharedInitiativeProducesRecommendation() {
        val choice = setOf(Res.string.signals_after_initiative)
        assertTrue(Res.string.signals_result_after_initiative in afterResult(completed(emptySet(), choice, emptySet(), emptySet(), choice)))
    }
}
