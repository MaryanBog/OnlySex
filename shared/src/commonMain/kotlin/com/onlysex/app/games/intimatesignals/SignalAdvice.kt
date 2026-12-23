package com.onlysex.app.games.intimatesignals

import onlysex.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource

internal fun beforeAdvice(limits: Set<StringResource>, moods: Set<StringResource>): StringResource = when {
    Res.string.signals_022 in limits -> Res.string.signals_039
    Res.string.signals_008 in moods || Res.string.signals_009 in moods ||
        Res.string.signals_018 in limits || Res.string.signals_019 in limits -> Res.string.signals_040
    Res.string.signals_020 in limits || Res.string.signals_021 in limits -> Res.string.signals_041
    else -> Res.string.signals_summary_talk
}

internal fun afterAdvice(discomfort: Boolean, empty: Boolean): StringResource = when {
    discomfort -> Res.string.signals_091
    empty -> Res.string.signals_092
    else -> Res.string.signals_093
}

// Only derived suggestions reach the UI; individual selections stay in memory.
internal fun beforeResult(session: SignalSession): List<StringResource> {
    if (session.summaryEmpty) return listOf(Res.string.signals_result_empty)
    val moods = session.summaryAnswer(0, 0) + session.summaryAnswer(1, 0)
    val limits = session.summaryAnswer(0, 2) + session.summaryAnswer(1, 2)
    val shared = session.summaryAnswer(0, 1) intersect session.summaryAnswer(1, 1)
    val cautious = moods.any { it in setOf(Res.string.signals_008, Res.string.signals_009) } || limits.any { it in setOf(Res.string.signals_018, Res.string.signals_019) }
    val familiar = cautious || limits.any { it in setOf(Res.string.signals_020, Res.string.signals_021) }
    val unknownLimits = (0..1).any { session.summaryAnswer(it, 2).isEmpty() }
    val suggestions = mutableListOf<StringResource>()
    if (Res.string.signals_022 in limits) suggestions += Res.string.signals_result_physical
    if (familiar) suggestions += Res.string.signals_result_novel
    if (unknownLimits) suggestions += Res.string.signals_result_unknown
    suggestions += when {
        cautious -> Res.string.signals_result_slow
        (session.summaryAnswer(0, 0) intersect session.summaryAnswer(1, 0)).any { it in setOf(Res.string.signals_005, Res.string.signals_007) } -> Res.string.signals_result_play
        Res.string.signals_004 in moods -> Res.string.signals_result_calm
        else -> Res.string.signals_result_base
    }
    val options = listOf(
        Res.string.signals_011 to Res.string.signals_result_affection,
        Res.string.signals_012 to Res.string.signals_result_talk,
        Res.string.signals_013 to Res.string.signals_result_connect,
        Res.string.signals_014 to Res.string.signals_result_new,
        Res.string.signals_015 to Res.string.signals_result_rest,
        Res.string.signals_016 to Res.string.signals_result_time
    )
    suggestions += options.filter { (key, _) -> key in shared && (key != Res.string.signals_014 || (!familiar && !unknownLimits && Res.string.signals_022 !in limits)) && (key != Res.string.signals_013 || (!unknownLimits && !cautious && Res.string.signals_022 !in limits)) }.map { it.second }
    if (shared.isEmpty()) suggestions += Res.string.signals_result_check_first
    else if (!unknownLimits && !cautious && Res.string.signals_022 !in limits) suggestions += Res.string.signals_result_initiative
    return suggestions.distinct()
}

internal fun afterResult(session: SignalSession): List<StringResource> {
    if (session.summaryEmpty) return listOf(Res.string.signals_result_empty)
    val moods = session.summaryAnswer(0, 0) + session.summaryAnswer(1, 0)
    if (Res.string.signals_070 in moods) return listOf(Res.string.signals_result_care)
    val shared = session.summaryAnswer(0, 1) intersect session.summaryAnswer(1, 1)
    val next = session.summaryAnswer(0, 2) intersect session.summaryAnswer(1, 2)
    val positive = setOf(Res.string.signals_066, Res.string.signals_068)
    val bothPositive = (0..1).all { player -> session.summaryAnswer(player, 0).any { it in positive } }
    val suggestions = mutableListOf(if (!bothPositive || Res.string.signals_069 in moods || Res.string.signals_after_neutral in moods) Res.string.signals_result_reflect else Res.string.signals_result_positive)
    suggestions += listOf(
        Res.string.signals_after_affection to Res.string.signals_result_warm,
        Res.string.signals_072 to Res.string.signals_result_listen,
        Res.string.signals_073 to Res.string.signals_result_attention,
        Res.string.signals_074 to Res.string.signals_result_trust,
        Res.string.signals_075 to Res.string.signals_result_fun,
        Res.string.signals_076 to Res.string.signals_result_understand,
        Res.string.signals_after_initiative to Res.string.signals_result_after_initiative
    ).filter { it.first in shared }.map { it.second }
    suggestions += listOf(
        Res.string.signals_078 to Res.string.signals_result_kind,
        Res.string.signals_079 to Res.string.signals_result_communicate,
        Res.string.signals_080 to Res.string.signals_result_moretime,
        Res.string.signals_081 to Res.string.signals_result_variety,
        Res.string.signals_082 to Res.string.signals_result_spontaneous,
        Res.string.signals_083 to Res.string.signals_result_feedback
    ).filter { it.first in next }.map { it.second }
    if (Res.string.signals_084 in next) suggestions += Res.string.signals_result_maintain
    val first = session.summaryAnswer(0, 2)
    val second = session.summaryAnswer(1, 2)
    if (first.isEmpty() || second.isEmpty()) suggestions += Res.string.signals_result_after_missing
    else if (first != second) suggestions += Res.string.signals_result_after_different
    return suggestions.distinct()
}
