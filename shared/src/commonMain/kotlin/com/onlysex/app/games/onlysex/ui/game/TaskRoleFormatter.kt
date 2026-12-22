package com.onlysex.app.games.onlysex.ui.game

import androidx.compose.runtime.Composable
import onlysex.shared.generated.resources.Res
import onlysex.shared.generated.resources.onlysex_role_observer
import onlysex.shared.generated.resources.onlysex_role_participant
import onlysex.shared.generated.resources.onlysex_role_performer
import onlysex.shared.generated.resources.onlysex_role_receiver
import onlysex.shared.generated.resources.onlysex_role_takes_turns
import org.jetbrains.compose.resources.stringResource

@Composable
fun formatTaskRole(role: String?): String {
    if (role.isNullOrBlank()) {
        return stringResource(Res.string.onlysex_role_participant)
    }

    return when (role.lowercase()) {
        "active",
        "active_player",
        "giver",
        "performer" -> {
            stringResource(Res.string.onlysex_role_performer)
        }

        "partner",
        "receiver",
        "recipient" -> {
            stringResource(Res.string.onlysex_role_receiver)
        }

        "observer",
        "watcher" -> {
            stringResource(Res.string.onlysex_role_observer)
        }

        "mutual" -> {
            stringResource(Res.string.onlysex_role_takes_turns)
        }

        else -> {
            role
                .replace("_", " ")
                .replace("-", " ")
                .uppercase()
        }
    }
}