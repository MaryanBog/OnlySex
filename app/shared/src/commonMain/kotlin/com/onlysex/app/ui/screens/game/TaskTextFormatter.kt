package com.onlysex.app.ui.screens.game

fun formatTaskText(
    text: String,
    partner1Name: String,
    partner2Name: String?,
    partner1Role: String?,
    partner2Role: String?
): String {
    if (partner2Name == null) {
        return text
            .replace("your partner", partner1Name, ignoreCase = true)
            .replace("партнёра", "партнёра ($partner1Name)")
            .replace("партнёру", "партнёру ($partner1Name)")
            .replace("партнёром", "партнёром ($partner1Name)")
            .replace("партнёре", "партнёре ($partner1Name)")
    }

    val observerName = when {
        partner1Role.equals("observer", ignoreCase = true) -> partner1Name
        partner2Role.equals("observer", ignoreCase = true) -> partner2Name
        else -> partner2Name
    }

    val firstActorName = if (partner1Role.equals("observer", ignoreCase = true)) partner2Name else partner1Name

    return text
        .replace("the observing partner", observerName, ignoreCase = true)
        .replace("the observer", observerName, ignoreCase = true)
        .replace("both partners", "$partner1Name and $partner2Name", ignoreCase = true)
        .replace("one of your partners", firstActorName, ignoreCase = true)
        .replace("one partner", firstActorName, ignoreCase = true)
        .replace("the other partner", observerName, ignoreCase = true)
        .replace("your partners", "$partner1Name and $partner2Name", ignoreCase = true)
        .replace("your partner", firstActorName, ignoreCase = true)
        .replace("наблюдающего партнёра", "наблюдающего партнёра ($observerName)")
        .replace("наблюдающему партнёру", "наблюдающему партнёру ($observerName)")
        .replace("наблюдающим партнёром", "наблюдающим партнёром ($observerName)")
        .replace("наблюдатель", "наблюдатель ($observerName)")
        .replace("наблюдателя", "наблюдателя ($observerName)")
        .replace("обоих партнёров", "обоих партнёров ($partner1Name и $partner2Name)")
        .replace("обоим партнёрам", "обоим партнёрам ($partner1Name и $partner2Name)")
        .replace("обоими партнёрами", "обоими партнёрами ($partner1Name и $partner2Name)")
        .replace("двумя остальными", "двумя остальными ($partner1Name и $partner2Name)")
        .replace("двух остальных", "двух остальных ($partner1Name и $partner2Name)")
        .replace("одного партнёра", "одного партнёра ($firstActorName)")
        .replace("одному партнёру", "одному партнёру ($firstActorName)")
        .replace("второго партнёра", "второго партнёра ($observerName)")
        .replace("второму партнёру", "второму партнёру ($observerName)")
}
