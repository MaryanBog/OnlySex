package com.onlysex.app.games.secretdesires.engine

import com.onlysex.app.games.secretdesires.data.DefaultDesireDeck
import com.onlysex.app.games.secretdesires.model.*
import com.onlysex.app.core.model.Gender

internal object DesiresEngine {
    const val ROUND_SIZE = 15

    fun eligibleCards(categories: Set<DesireCategory>, playerCount: Int) =
        DefaultDesireDeck.filter { it.category in categories && (playerCount == 2 || it.supportsTrio) }

    fun cycleGender(state: DesiresSession, index: Int): DesiresSession {
        if (index !in state.playerGenders.indices) return state
        val genders = Gender.entries
        val next = genders[(genders.indexOf(state.playerGenders[index]) + 1) % genders.size]
        return state.copy(playerGenders = state.playerGenders.toMutableList().apply { set(index, next) })
    }

    fun toggleCategory(state: DesiresSession, category: DesireCategory): DesiresSession {
        val selected = state.selectedCategories
        return state.copy(selectedCategories = if (category !in selected) selected + category
            else if (selected.size > 1) selected - category else selected)
    }

    fun startRound(state: DesiresSession) = state.copy(
        activeDeck = eligibleCards(state.selectedCategories, state.playerCount).shuffled().take(ROUND_SIZE),
        currentPlayerIndex = 0, currentCardIndex = 0, allVotes = emptyMap(), phase = DesiresPhase.PASS_DEVICE
    )

    fun resetRound(state: DesiresSession) = state.copy(
        phase = DesiresPhase.CATEGORIES, activeDeck = emptyList(),
        currentPlayerIndex = 0, currentCardIndex = 0, allVotes = emptyMap()
    )

    fun ready(state: DesiresSession) = if (state.phase == DesiresPhase.PASS_DEVICE)
        state.copy(currentCardIndex = 0, phase = DesiresPhase.SWIPING) else state

    fun advancePlayer(state: DesiresSession) = if (state.currentPlayerIndex + 1 < state.playerCount)
        state.copy(currentPlayerIndex = state.currentPlayerIndex + 1, phase = DesiresPhase.PASS_DEVICE)
    else state.copy(phase = DesiresPhase.RESULTS)

    fun vote(state: DesiresSession, vote: SwipeVote): DesiresSession {
        if (state.phase != DesiresPhase.SWIPING) return state
        val card = state.activeDeck.getOrNull(state.currentCardIndex) ?: return state
        val playerVotes = state.allVotes[state.currentPlayerIndex].orEmpty() + (card.id to vote)
        val updated = state.copy(allVotes = state.allVotes + (state.currentPlayerIndex to playerVotes))
        return if (state.currentCardIndex + 1 < state.activeDeck.size)
            updated.copy(currentCardIndex = state.currentCardIndex + 1)
        else advancePlayer(updated)
    }

    fun matches(deck: List<DesireCard>, playerCount: Int, votes: Map<Int, Map<String, SwipeVote>>): Pair<List<DesireCard>, List<DesireCard>> {
        val exact = deck.filter { card -> (0 until playerCount).all { votes[it]?.get(card.id) == SwipeVote.YES } }
        val pool = exact.ifEmpty { deck.filter { card -> (0 until playerCount).all {
            votes[it]?.get(card.id) in setOf(SwipeVote.YES, SwipeVote.MAYBE)
        } } }
        return exact to pool
    }
}
