package com.onlysex.app.games.intimatesignals

import org.jetbrains.compose.resources.StringResource

// In-memory only; each questionnaire owns its own instance.
internal class SignalSession private constructor(
    val started: Boolean,
    val step: Int,
    val handover: Boolean,
    val choices: Set<StringResource>,
    private val answers: Map<Int, Set<StringResource>>
) {
    constructor() : this(false, 0, false, emptySet(), emptyMap())

    private val answering get() = started && !handover && step < 6
    val summaryVisible get() = started && !handover && step == 6
    val summaryEmpty get() = !summaryVisible || answers.isEmpty()

    fun reset() = SignalSession()

    fun start() = if (started) this else SignalSession(true, 0, false, emptySet(), emptyMap())
    fun confirm() = if (!handover) this else SignalSession(started, step, false, emptySet(), answers)

    fun toggle(option: StringResource, options: List<StringResource>, exclusive: StringResource?): SignalSession {
        if (!answering || option !in options) return this
        return SignalSession(started, step, false, toggleSignalAnswer(choices, option, exclusive), answers)
    }

    fun advance(skip: Boolean): SignalSession {
        if (!answering || (!skip && choices.isEmpty())) return this
        val next = step + 1
        val submitted = if (skip) answers else answers + (step to choices.toSet())
        return SignalSession(started, next, next == 3 || next == 6, emptySet(), submitted)
    }

    fun summaryAnswer(player: Int, question: Int): Set<StringResource> =
        if (summaryVisible && player in 0..1 && question in 0..2) answers[player * 3 + question].orEmpty() else emptySet()
}
