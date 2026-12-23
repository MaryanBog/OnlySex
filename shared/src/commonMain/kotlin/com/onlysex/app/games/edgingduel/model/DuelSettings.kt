package com.onlysex.app.games.edgingduel.model

enum class DuelMode { DUEL, TOGETHER, CHAOS }
enum class DuelRounds(val count: Int?) { QUICK(5), CLASSIC(10), MARATHON(20), ENDLESS(null) }
data class DuelSettings(
    val mode: DuelMode = DuelMode.DUEL,
    val level: Int = 2,
    val progressive: Boolean = false,
    val rounds: DuelRounds = DuelRounds.QUICK,
    val totemIds: List<String> = emptyList()
) {
    val ready: Boolean get() = level in 1..5 && totemIds.size == 2 && totemIds.distinct().size == 2
}
