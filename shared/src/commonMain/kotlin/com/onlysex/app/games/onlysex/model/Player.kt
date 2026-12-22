package com.onlysex.app.games.onlysex.model

import com.onlysex.app.core.model.Gender

data class Player(
    val number: Int,
    val gender: Gender? = null,
    val totemId: String? = null,
    val penaltyId: String? = null
)