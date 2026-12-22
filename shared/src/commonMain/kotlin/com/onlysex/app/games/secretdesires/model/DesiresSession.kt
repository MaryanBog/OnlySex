package com.onlysex.app.games.secretdesires.model

import com.onlysex.app.core.model.Gender

internal enum class DesiresPhase {
    WELCOME,
    PLAYERS,
    CATEGORIES,
    PASS_DEVICE,
    SWIPING,
    RESULTS
}

enum class SwipeVote {
    NO, MAYBE, YES
}

internal data class DesiresSession(
    val phase: DesiresPhase = DesiresPhase.WELCOME,
    val playerCount: Int = 2,
    val playerGenders: List<Gender> = listOf(Gender.MALE, Gender.FEMALE, Gender.NON_BINARY),
    val selectedCategories: Set<DesireCategory> = DesireCategory.entries.toSet(),
    val activeDeck: List<DesireCard> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val currentCardIndex: Int = 0,
    val allVotes: Map<Int, Map<String, SwipeVote>> = emptyMap()
)
