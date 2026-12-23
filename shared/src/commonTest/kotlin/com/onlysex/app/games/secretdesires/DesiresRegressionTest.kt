package com.onlysex.app.games.secretdesires

import com.onlysex.app.games.secretdesires.engine.DesiresEngine
import com.onlysex.app.games.secretdesires.model.*
import kotlin.test.*

class DesiresRegressionTest {
    @Test fun leavingRoundClearsPrivateAnswersAndDeck() {
        val initial = DesiresSession()
        val round = DesiresEngine.ready(DesiresEngine.startRound(initial))
        val voted = DesiresEngine.vote(round, SwipeVote.YES)
        assertTrue(voted.allVotes.isNotEmpty())
        val reset = DesiresEngine.resetRound(voted)
        assertTrue(reset.allVotes.isEmpty())
        assertTrue(reset.activeDeck.isEmpty())
        assertEquals(0, reset.currentCardIndex)
        assertEquals(0, reset.currentPlayerIndex)
        assertEquals(DesiresPhase.CATEGORIES, reset.phase)
        assertEquals(initial.selectedCategories, reset.selectedCategories)
        assertEquals(initial.playerGenders, reset.playerGenders)
    }

    @Test fun readyCannotRestartVotingOrBypassSetup() {
        val initial = DesiresSession()
        assertEquals(initial, DesiresEngine.ready(initial))
        val voting = DesiresEngine.ready(DesiresEngine.startRound(initial))
        val voted = DesiresEngine.vote(voting, SwipeVote.MAYBE)
        assertEquals(voted, DesiresEngine.ready(voted))
    }

    @Test fun newRoundDoesNotInheritVotes() {
        val first = DesiresEngine.ready(DesiresEngine.startRound(DesiresSession()))
        val voted = DesiresEngine.vote(first, SwipeVote.NO)
        val second = DesiresEngine.startRound(voted)
        assertTrue(second.allVotes.isEmpty())
        assertEquals(0, second.currentCardIndex)
        assertEquals(0, second.currentPlayerIndex)
        assertEquals(DesiresPhase.PASS_DEVICE, second.phase)
    }

    @Test fun invalidGenderIndexDoesNotChangeState() {
        val state = DesiresSession()
        assertEquals(state, DesiresEngine.cycleGender(state, -1))
        assertEquals(state, DesiresEngine.cycleGender(state, state.playerGenders.size))
    }
}
