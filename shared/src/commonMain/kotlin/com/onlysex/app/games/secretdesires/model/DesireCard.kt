package com.onlysex.app.games.secretdesires.model

enum class DesireCategory(
    val titleEn: String,
    val titleRu: String
) {
    ROMANCE("Romance & Massage", "Нежность и массаж"),
    ORAL("Oral & Teasing", "Оральные ласки"),
    DOMINATION("Domination & Control", "Доминирование"),
    BONDAGE("Bondage & Toys", "Связывание и игрушки"),
    BOLD("Bold & Anal Play", "Смелые практики"),
    ROLEPLAY("Roleplay & Dirty Talk", "Ролевые и разговоры")
}

data class DesireCard(
    val id: String,
    val category: DesireCategory,
    val titleEn: String,
    val titleRu: String,
    val descriptionEn: String,
    val descriptionRu: String,
    val supportsTrio: Boolean = true
)
