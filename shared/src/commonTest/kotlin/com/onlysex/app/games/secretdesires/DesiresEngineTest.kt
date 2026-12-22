package com.onlysex.app.games.secretdesires

import com.onlysex.app.games.secretdesires.engine.DesiresEngine
import com.onlysex.app.games.secretdesires.model.*
import kotlin.test.*

class DesiresEngineTest {
    @Test fun deckRespectsCategoriesAndPlayerCount() {
        for (count in 2..3) {
            for (categories in DesireCategory.entries.map { setOf(it) } + listOf(DesireCategory.entries.toSet())) {
                val state = DesiresSession(playerCount = count, selectedCategories = categories)
                val round = DesiresEngine.startRound(state)
                assertEquals(minOf(15, DesiresEngine.eligibleCards(categories, count).size), round.activeDeck.size)
                assertEquals(round.activeDeck.size, round.activeDeck.map { it.id }.toSet().size)
                assertTrue(round.activeDeck.all { it.category in categories && (count == 2 || it.supportsTrio) })
                assertEquals(DesiresPhase.PASS_DEVICE, round.phase)
            }
        }
    }

    @Test fun completeRoundForTwoAndThreePlayers() {
        for (count in 2..3) {
            var state = DesiresEngine.startRound(DesiresSession(playerCount = count))
            assertEquals(15, state.activeDeck.size)
            assertEquals(state, DesiresEngine.vote(state, SwipeVote.YES))
            repeat(count) { player ->
                assertEquals(player, state.currentPlayerIndex)
                assertEquals(DesiresPhase.PASS_DEVICE, state.phase)
                state = DesiresEngine.ready(state)
                repeat(state.activeDeck.size) { card ->
                    assertEquals(card, state.currentCardIndex)
                    state = DesiresEngine.vote(state, SwipeVote.YES)
                }
                assertEquals(state.activeDeck.size, state.allVotes[player]?.size)
            }
            assertEquals(DesiresPhase.RESULTS, state.phase)
            assertEquals(count, state.allVotes.size)
            assertEquals(state.activeDeck, DesiresEngine.matches(state.activeDeck, count, state.allVotes).first)
            assertEquals(state, DesiresEngine.vote(state, SwipeVote.NO))
        }
    }

    @Test fun matchingRequiresAllPlayersAndPrefersExactMatches() {
        val deck = DesiresEngine.eligibleCards(DesireCategory.entries.toSet(), 3).take(4)
        assertEquals(4, deck.size)
        val votes = mapOf(0 to deck.associate { it.id to SwipeVote.YES },
            1 to mapOf(deck[0].id to SwipeVote.YES, deck[1].id to SwipeVote.MAYBE, deck[2].id to SwipeVote.NO),
            2 to deck.associate { it.id to SwipeVote.YES })
        val (exact, pool) = DesiresEngine.matches(deck, 3, votes)
        assertEquals(listOf(deck[0]), exact)
        assertEquals(exact, pool)
        val fallback = DesiresEngine.matches(deck.drop(1), 3, votes)
        assertTrue(fallback.first.isEmpty())
        assertEquals(listOf(deck[1]), fallback.second)
        assertTrue(DesiresEngine.matches(deck, 3, votes - 2).second.isEmpty())
    }

    @Test fun lastCategoryCannotBeRemovedAndGenderCycles() {
        val category = DesireCategory.entries.first()
        val state = DesiresSession(selectedCategories = setOf(category))
        assertEquals(state, DesiresEngine.toggleCategory(state, category))
        var next = state
        repeat(state.playerGenders.size) { next = DesiresEngine.cycleGender(next, 0) }
        assertEquals(state, next)
    }
}
