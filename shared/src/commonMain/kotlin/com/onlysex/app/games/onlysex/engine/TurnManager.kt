package com.onlysex.app.games.onlysex.engine

import kotlin.random.Random

object TurnManager {

    fun randomFirstPlayer(playerCount: Int): Int {
        require(playerCount in 1..3)
        return Random.nextInt(playerCount)
    }

    fun nextPlayerIndex(
        currentPlayerIndex: Int,
        playerCount: Int
    ): Int {
        require(playerCount in 1..3)
        require(currentPlayerIndex in 0 until playerCount)
        return (currentPlayerIndex + 1) % playerCount
    }
}