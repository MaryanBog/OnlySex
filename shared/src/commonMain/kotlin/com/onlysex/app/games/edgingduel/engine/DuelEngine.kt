package com.onlysex.app.games.edgingduel.engine

import com.onlysex.app.games.edgingduel.model.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.random.Random

enum class DuelPhase {
    READY_CHECK,
    RUNNING,
    PAUSED,
    OUTCOME_CHECK,
    MINI_GAME,
    GAME_OVER
}

enum class RoundOutcome {
    COMPLETED,
    SKIPPED
}

data class DuelPlayerInfo(
    val id: String,
    val name: String,
    val icon: String
)

fun totemEmoji(idOrAsset: String): String {
    val key = idOrAsset.lowercase()
    return when {
        "wolf" in key -> "🐺"
        "rabbit" in key || "bunny" in key -> "🐇"
        "fox" in key -> "🦊"
        "cat" in key || "panther" in key -> "🐆"
        "snake" in key || "viper" in key -> "🐍"
        "raven" in key || "crow" in key -> "🐦‍⬛"
        "lion" in key || "tiger" in key -> "🦁"
        "deer" in key || "stag" in key -> "🦌"
        "bear" in key -> "🐻"
        "owl" in key -> "🦉"
        "dragon" in key -> "🐉"
        else -> "🎭"
    }
}

data class DuelSessionState(
    val settings: DuelSettings,
    val players: List<DuelPlayerInfo>,
    val roundNumber: Int = 1,
    val activePlayerIndex: Int = 0,
    val phase: DuelPhase = DuelPhase.READY_CHECK,
    val effectiveLevel: Int = settings.level,
    val totalRoundMs: Long = 30_000L,
    val remainingMs: Long = 30_000L,
    val promptIndex: Int = 0,
    val scores: List<Int> = listOf(0, 0),
    val teamScore: Int = 0,
    val completedCounts: List<Int> = listOf(0, 0),
    val skippedCounts: List<Int> = listOf(0, 0),
    val playerHands: List<List<TacticalCardType>> = listOf(emptyList(), emptyList()),
    val handRevealed: Boolean = false,
    val activeCardsInRound: List<TacticalCardType> = emptyList(),
    val activeMultiplier: Int = 1,
    val bonusPointsPending: Int = 0,
    val stealPending: Boolean = false,
    val currentEvent: DuelRandomEvent? = null,
    val activeMiniGame: DuelMiniGame? = null,
    val miniGameRunning: Boolean = false,
    val lastOutcome: RoundOutcome? = null,
    val stoppedEarly: Boolean = false
) {
    val totalRounds: Int? get() = settings.rounds.count
    val isEndless: Boolean get() = totalRounds == null
    val activePlayer: DuelPlayerInfo get() = players.getOrElse(activePlayerIndex) { DuelPlayerInfo("1", "Player 1", "🐺") }
    val opponentPlayer: DuelPlayerInfo get() = players.getOrElse((activePlayerIndex + 1) % 2) { DuelPlayerInfo("2", "Player 2", "🐇") }
    val activeHand: List<TacticalCardType> get() = playerHands.getOrElse(activePlayerIndex) { emptyList() }
    val progress: Float get() = if (totalRoundMs <= 0L) 0f else (remainingMs.toFloat() / totalRoundMs).coerceIn(0f, 1f)
    val formattedTimer: String get() {
        val totalSec = ceil(max(0L, remainingMs) / 1000.0).toInt()
        val mins = totalSec / 60
        val secs = totalSec % 60
        return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    }
}

object DuelEngine {

    private fun drawCards(count: Int): List<TacticalCardType> =
        DuelCatalog.allCards.shuffled().take(count)

    fun createSession(settings: DuelSettings, players: List<DuelPlayerInfo>): DuelSessionState {
        val safePlayers = listOf(
            players.getOrElse(0) { DuelPlayerInfo("p1", "Wolf", "🐺") },
            players.getOrElse(1) { DuelPlayerInfo("p2", "Rabbit", "🐇") }
        )
        return configureRound(
            DuelSessionState(
                settings = settings,
                players = safePlayers,
                roundNumber = 1,
                activePlayerIndex = 0,
                playerHands = listOf(drawCards(3), drawCards(3))
            )
        )
    }

    fun configureRound(state: DuelSessionState): DuelSessionState {
        val level = computeEffectiveLevel(state.settings, state.roundNumber)
        val baseSec = 20 + level * 10

        val eventChance = when (state.settings.mode) {
            DuelMode.CHAOS -> 0.85f
            DuelMode.DUEL -> 0.45f
            DuelMode.TOGETHER -> 0.50f
        }
        val event = if (state.roundNumber > 1 && Random.nextFloat() < eventChance) {
            DuelCatalog.randomEvents.random()
        } else {
            null
        }

        val eventDelta = event?.timerDeltaSec ?: 0
        val roundMs = max(15, baseSec + eventDelta) * 1000L

        return state.copy(
            phase = DuelPhase.READY_CHECK,
            effectiveLevel = level,
            totalRoundMs = roundMs,
            remainingMs = roundMs,
            promptIndex = (state.roundNumber - 1 + Random.nextInt(4)) % 6,
            handRevealed = false,
            activeCardsInRound = emptyList(),
            activeMultiplier = 1,
            bonusPointsPending = event?.bonusPoints ?: 0,
            stealPending = false,
            currentEvent = event,
            activeMiniGame = null,
            miniGameRunning = false,
            lastOutcome = null
        )
    }

    private fun computeEffectiveLevel(settings: DuelSettings, roundNumber: Int): Int {
        if (!settings.progressive) return settings.level.coerceIn(1, 5)
        val total = settings.rounds.count ?: 10
        val ratio = ((roundNumber - 1).toFloat() / max(1, total - 1)).coerceIn(0f, 1f)
        val scaled = 1 + (ratio * (settings.level - 1)).toInt()
        return scaled.coerceIn(1, settings.level.coerceIn(1, 5))
    }

    fun toggleHandVisibility(state: DuelSessionState): DuelSessionState =
        state.copy(handRevealed = !state.handRevealed)

    fun useTacticalCard(state: DuelSessionState, cardIndex: Int): DuelSessionState {
        val idx = state.activePlayerIndex
        val hand = state.activeHand
        if (cardIndex !in hand.indices) return state
        val card = hand[cardIndex]

        val updatedHand = hand.toMutableList().apply { removeAt(cardIndex) }
        var newTotalMs = state.totalRoundMs
        var newRemainingMs = state.remainingMs
        var newActiveIdx = idx
        var newMultiplier = state.activeMultiplier
        var newBonus = state.bonusPointsPending
        var newSteal = state.stealPending

        when (card) {
            TacticalCardType.DOUBLE -> newMultiplier *= 2
            TacticalCardType.EXTEND -> {
                newTotalMs += 15_000L
                newRemainingMs += 15_000L
            }
            TacticalCardType.SHORTEN -> {
                newRemainingMs = max(10_000L, newRemainingMs - 10_000L)
                newTotalMs = max(newRemainingMs, newTotalMs - 10_000L)
            }
            TacticalCardType.SWAP -> newActiveIdx = (idx + 1) % 2
            TacticalCardType.STEAL -> newSteal = true
            TacticalCardType.BLINDFOLD -> newBonus += 15
            TacticalCardType.SECOND_WIND -> newBonus += 20
            TacticalCardType.DRAW_TWO -> {
                val extra = DuelCatalog.allCards.filter { it !in updatedHand }.shuffled().take(2)
                for (c in extra) {
                    if (updatedHand.size < 5) updatedHand.add(c)
                }
            }
            TacticalCardType.SHIELD,
            TacticalCardType.FREEZE,
            TacticalCardType.WHISPER,
            TacticalCardType.PACE_SHIFT -> Unit
        }

        val updatedHands = state.playerHands.toMutableList().apply { this[idx] = updatedHand }
        return state.copy(
            activePlayerIndex = newActiveIdx,
            playerHands = updatedHands,
            totalRoundMs = newTotalMs,
            remainingMs = newRemainingMs,
            activeCardsInRound = state.activeCardsInRound + card,
            activeMultiplier = newMultiplier,
            bonusPointsPending = newBonus,
            stealPending = newSteal,
            handRevealed = if (newActiveIdx != idx) false else state.handRevealed
        )
    }

    fun confirmReady(state: DuelSessionState): DuelSessionState {
        if (state.phase != DuelPhase.READY_CHECK) return state
        return state.copy(phase = DuelPhase.RUNNING, handRevealed = false)
    }

    fun pause(state: DuelSessionState): DuelSessionState {
        if (state.phase != DuelPhase.RUNNING) return state
        return state.copy(phase = DuelPhase.PAUSED)
    }

    fun resume(state: DuelSessionState): DuelSessionState {
        if (state.phase != DuelPhase.PAUSED) return state
        return state.copy(phase = DuelPhase.RUNNING)
    }

    fun onTick(state: DuelSessionState, deltaMs: Long): DuelSessionState {
        if (deltaMs <= 0L) return state
        if (state.phase == DuelPhase.RUNNING) {
            val nextRemaining = max(0L, state.remainingMs - deltaMs)
            return if (nextRemaining == 0L) {
                state.copy(remainingMs = 0L, phase = DuelPhase.OUTCOME_CHECK)
            } else {
                state.copy(remainingMs = nextRemaining)
            }
        }
        if (state.phase == DuelPhase.MINI_GAME && state.miniGameRunning) {
            val nextRemaining = max(0L, state.remainingMs - deltaMs)
            return if (nextRemaining == 0L) {
                state.copy(remainingMs = 0L, miniGameRunning = false)
            } else {
                state.copy(remainingMs = nextRemaining)
            }
        }
        return state
    }

    fun recordOutcome(state: DuelSessionState, completed: Boolean): DuelSessionState {
        val idx = state.activePlayerIndex
        val oppIdx = (idx + 1) % 2
        val basePoints = 10 + state.effectiveLevel * 5
        val earned = if (completed) (basePoints * state.activeMultiplier) + state.bonusPointsPending else 0

        val updatedScores = state.scores.toMutableList().apply {
            this[idx] = this[idx] + earned
            if (completed && state.stealPending) {
                val stolen = minOf(15, this[oppIdx])
                this[oppIdx] -= stolen
                this[idx] += stolen
            }
        }
        val updatedTeam = state.teamScore + earned
        val updatedCompleted = state.completedCounts.toMutableList().apply {
            if (completed) this[idx] = this[idx] + 1
        }
        val updatedSkipped = state.skippedCounts.toMutableList().apply {
            if (!completed) this[idx] = this[idx] + 1
        }

        // Draw 1 new tactical card at end of round if hand < 5
        val updatedHands = state.playerHands.toMutableList().apply {
            val hand = this[idx].toMutableList()
            if (hand.size < 5) {
                val candidate = DuelCatalog.allCards.filter { it !in hand }.randomOrNull()
                if (candidate != null) hand.add(candidate)
            }
            this[idx] = hand
        }

        val resolved = state.copy(
            scores = updatedScores,
            teamScore = updatedTeam,
            completedCounts = updatedCompleted,
            skippedCounts = updatedSkipped,
            playerHands = updatedHands,
            lastOutcome = if (completed) RoundOutcome.COMPLETED else RoundOutcome.SKIPPED
        )

        // Trigger mini-game every 2nd round (or 60% chance in Chaos) before final round
        val maxRounds = resolved.totalRounds
        val isFinalRound = maxRounds != null && resolved.roundNumber >= maxRounds
        val shouldTriggerMiniGame = !isFinalRound && (
            resolved.roundNumber % 2 == 0 ||
            (resolved.settings.mode == DuelMode.CHAOS && Random.nextFloat() < 0.6f)
        )

        return if (shouldTriggerMiniGame) {
            val mg = DuelCatalog.miniGames.random()
            val mgMs = mg.durationSec * 1000L
            resolved.copy(
                phase = DuelPhase.MINI_GAME,
                activeMiniGame = mg,
                totalRoundMs = mgMs,
                remainingMs = mgMs,
                miniGameRunning = false
            )
        } else {
            advanceToNextRound(resolved)
        }
    }

    fun startMiniGameTimer(state: DuelSessionState): DuelSessionState {
        if (state.phase != DuelPhase.MINI_GAME) return state
        return state.copy(miniGameRunning = true)
    }

    fun completeMiniGame(state: DuelSessionState, won: Boolean): DuelSessionState {
        val mg = state.activeMiniGame
        val reward = if (won && mg != null) mg.rewardPoints else 0
        val idx = state.activePlayerIndex
        val updatedScores = state.scores.toMutableList().apply {
            this[idx] = this[idx] + reward
        }
        val updatedTeam = state.teamScore + reward
        return advanceToNextRound(
            state.copy(
                scores = updatedScores,
                teamScore = updatedTeam,
                activeMiniGame = null,
                miniGameRunning = false
            )
        )
    }

    fun skipWithoutPenalty(state: DuelSessionState): DuelSessionState {
        if (state.phase == DuelPhase.GAME_OVER) return state
        return recordOutcome(state, completed = false)
    }

    private fun advanceToNextRound(state: DuelSessionState): DuelSessionState {
        val maxRounds = state.totalRounds
        if (maxRounds != null && state.roundNumber >= maxRounds) {
            return state.copy(phase = DuelPhase.GAME_OVER)
        }
        val nextRound = state.roundNumber + 1
        val nextPlayer = when (state.settings.mode) {
            DuelMode.CHAOS -> Random.nextInt(2)
            else -> (state.activePlayerIndex + 1) % 2
        }
        return configureRound(
            state.copy(
                roundNumber = nextRound,
                activePlayerIndex = nextPlayer
            )
        )
    }

    fun stopUnconditionally(state: DuelSessionState): DuelSessionState {
        return state.copy(
            phase = DuelPhase.GAME_OVER,
            stoppedEarly = true
        )
    }
}
