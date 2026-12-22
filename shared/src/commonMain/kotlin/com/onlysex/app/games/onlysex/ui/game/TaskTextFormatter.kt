package com.onlysex.app.games.onlysex.ui.game

private data class TotemForms(
    val nom: String,
    val gen: String,
    val dat: String,
    val acc: String,
    val ins: String
)

private val ruTotemForms = listOf(
    TotemForms("Кролик", "Кролика", "Кролику", "Кролика", "Кроликом"),
    TotemForms("Крольчиха", "Крольчихи", "Крольчихе", "Крольчиху", "Крольчихой"),
    TotemForms("Пантера", "Пантеры", "Пантере", "Пантеру", "Пантерой"),
    TotemForms("Волк", "Волка", "Волку", "Волка", "Волком"),
    TotemForms("Волчица", "Волчицы", "Волчице", "Волчицу", "Волчицей"),
    TotemForms("Лис", "Лиса", "Лису", "Лиса", "Лисом"),
    TotemForms("Лисица", "Лисицы", "Лисице", "Лисицу", "Лисицей"),
    TotemForms("Тигр", "Тигра", "Тигру", "Тигра", "Тигром"),
    TotemForms("Тигрица", "Тигрицы", "Тигрице", "Тигрицу", "Тигрицей"),
    TotemForms("Змея", "Змеи", "Змее", "Змею", "Змеёй"),
    TotemForms("Лев", "Льва", "Льву", "Льва", "Львом"),
    TotemForms("Львица", "Львицы", "Львице", "Львицу", "Львицей"),
    TotemForms("Чёрная кошка", "Чёрной кошки", "Чёрной кошке", "Чёрную кошку", "Чёрной кошкой")
).associateBy { it.nom }

private fun decline(name: String, case: String): String {
    val forms = ruTotemForms[name] ?: return name
    return when (case) {
        "gen" -> forms.gen
        "dat" -> forms.dat
        "acc" -> forms.acc
        "ins" -> forms.ins
        else -> forms.nom
    }
}

private fun declinePair(n1: String, n2: String, case: String): String =
    "${decline(n1, case)} и ${decline(n2, case)}"

fun formatTaskText(
    text: String,
    partner1Name: String,
    partner2Name: String?,
    partner1Role: String?,
    partner2Role: String?
): String {
    if (partner2Name == null) {
        val p1Acc = decline(partner1Name, "acc")
        val p1Dat = decline(partner1Name, "dat")
        val p1Ins = decline(partner1Name, "ins")
        return text
            .replace("your partner", partner1Name, ignoreCase = true)
            .replace("партнёра", p1Acc)
            .replace("партнёру", p1Dat)
            .replace("партнёром", p1Ins)
            .replace("партнёре", partner1Name)
    }

    val observerName = when {
        partner1Role.equals("observer", ignoreCase = true) -> partner1Name
        partner2Role.equals("observer", ignoreCase = true) -> partner2Name
        else -> partner2Name
    }
    val actorName = if (partner1Role.equals("observer", ignoreCase = true)) partner2Name else partner1Name

    return text
        .replace("the observing partner", observerName, ignoreCase = true)
        .replace("the observer", observerName, ignoreCase = true)
        .replace("both partners", "$partner1Name and $partner2Name", ignoreCase = true)
        .replace("one of your partners", actorName, ignoreCase = true)
        .replace("one partner", actorName, ignoreCase = true)
        .replace("the other partner", observerName, ignoreCase = true)
        .replace("your partners", "$partner1Name and $partner2Name", ignoreCase = true)
        .replace("your partner", actorName, ignoreCase = true)
        .replace("обоих партнёров", declinePair(partner1Name, partner2Name, "acc"))
        .replace("обоим партнёрам", declinePair(partner1Name, partner2Name, "dat"))
        .replace("обоими партнёрами", declinePair(partner1Name, partner2Name, "ins"))
        .replace("одного партнёра", decline(actorName, "acc"))
        .replace("одному партнёру", decline(actorName, "dat"))
        .replace("второго партнёра", decline(observerName, "acc"))
        .replace("второму партнёру", decline(observerName, "dat"))
        .replace("наблюдающего партнёра", decline(observerName, "acc"))
        .replace("наблюдающему партнёру", decline(observerName, "dat"))
        .replace("наблюдателя", decline(observerName, "gen"))
        .replace("наблюдатель", observerName)
        .replace("партнёра", decline(actorName, "acc"))
        .replace("партнёру", decline(actorName, "dat"))
        .replace("партнёром", decline(actorName, "ins"))
}
