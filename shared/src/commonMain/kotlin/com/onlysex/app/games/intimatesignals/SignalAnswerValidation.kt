package com.onlysex.app.games.intimatesignals

import org.jetbrains.compose.resources.StringResource

internal fun toggleSignalAnswer(
    choices: Set<StringResource>,
    option: StringResource,
    exclusive: StringResource?
): Set<StringResource> = when {
    option in choices -> choices - option
    option == exclusive -> setOf(option)
    exclusive != null -> (choices - exclusive) + option
    else -> choices + option
}
