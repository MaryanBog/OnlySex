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
