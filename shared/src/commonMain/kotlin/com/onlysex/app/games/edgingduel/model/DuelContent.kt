package com.onlysex.app.games.edgingduel.model

enum class TacticalCardType(
    val id: String,
    val icon: String,
    val titleEn: String,
    val titleRu: String,
    val descEn: String,
    val descRu: String
) {
    SHIELD("SHIELD", "🛡️", "Shield", "Щит", "Protects your score if you skip this round.", "Защищает ваши очки, если вы пропустите этот раунд."),
    DOUBLE("DOUBLE", "⚡", "Double Points", "Двойные очки", "Doubles the points earned in this round.", "Удваивает очки, заработанные в этом раунде."),
    EXTEND("EXTEND", "⏳", "Time Extend", "Продление", "Adds +15 seconds to the current round timer.", "Добавляет +15 секунд к таймеру текущего раунда."),
    SHORTEN("SHORTEN", "⏩", "Time Cut", "Ускорение", "Cuts 10 seconds off the current round timer.", "Сокращает таймер текущего раунда на 10 секунд."),
    SWAP("SWAP", "🔄", "Role Swap", "Смена ролей", "Switches Active Player and Opponent for this round.", "Меняет местами Активного игрока и Соперника в этом раунде."),
    STEAL("STEAL", "🦊", "Point Steal", "Перехват очков", "Transfers 15 points from opponent if you complete the round.", "Забирает 15 очков у соперника при успешном завершении раунда."),
    FREEZE("FREEZE", "❄️", "Stillness", "Замирание", "Opponent must hold completely still for 10 seconds.", "Соперник должен полностью замереть на 10 секунд."),
    WHISPER("WHISPER", "💋", "Whisper Command", "Шёпот", "Give one consensual whisper command during this round.", "Дайте одну согласованную команду шёпотом в этом раунде."),
    BLINDFOLD("BLINDFOLD", "🙈", "Eyes Closed", "Закрытые глаза", "Active player keeps eyes closed for +15 bonus points.", "Активный игрок держит глаза закрытыми за +15 бонусных очков."),
    PACE_SHIFT("PACE_SHIFT", "💓", "Tempo Shift", "Смена темпа", "Switch between ultra-slow and teasing pace on signal.", "Переключайтесь между сверхмедленным и дразнящим темпом."),
    DRAW_TWO("DRAW_TWO", "🃏", "Tactical Draw", "Добор карт", "Draw 2 new tactical cards into your hand (max 5).", "Возьмите 2 новые тактические карты в руку (макс. 5)."),
    SECOND_WIND("SECOND_WIND", "🔥", "Second Wind", "Второе дыхание", "Grants +20 bonus points immediately upon completion.", "Даёт +20 бонусных очков сразу после выполнения.")
}

data class DuelRandomEvent(
    val id: String,
    val icon: String,
    val titleEn: String,
    val titleRu: String,
    val descEn: String,
    val descRu: String,
    val timerDeltaSec: Int = 0,
    val bonusPoints: Int = 0
)

data class DuelMiniGame(
    val id: String,
    val icon: String,
    val titleEn: String,
    val titleRu: String,
    val rulesEn: String,
    val rulesRu: String,
    val durationSec: Int,
    val rewardPoints: Int
)

object DuelCatalog {
    val allCards = TacticalCardType.entries

    val randomEvents = listOf(
        DuelRandomEvent("ev_surge", "🔥", "Heat Surge", "Всплеск жара", "Timer increases by +10s, reward +15 pts!", "Таймер увеличен на +10 сек., награда +15 очков!", timerDeltaSec = 10, bonusPoints = 15),
        DuelRandomEvent("ev_mercy", "🕊️", "Mercy Window", "Окно передышки", "Timer reduced by 10s with full points.", "Таймер сокращён на 10 сек. с сохранением очков.", timerDeltaSec = -10, bonusPoints = 0),
        DuelRandomEvent("ev_gaze", "👁️", "Locked Gaze", "Взгляд глаза в глаза", "Keep eye contact for the whole round (+20 pts).", "Удерживайте зрительный контакт весь раунд (+20 очков).", bonusPoints = 20),
        DuelRandomEvent("ev_breath", "🌬️", "Synchronized Breath", "Единое дыхание", "Match breathing rhythm before starting (+15 pts).", "Синхронизируйте дыхание перед стартом (+15 очков).", bonusPoints = 15),
        DuelRandomEvent("ev_silence", "🤫", "Total Silence", "Полная тишина", "No spoken words allowed during this round (+20 pts).", "Ни единого слова вслух в этом раунде (+20 очков).", bonusPoints = 20),
        DuelRandomEvent("ev_tease", "✨", "Feather Touch", "Лёгкое касание", "Only ultra-light teasing touches allowed (+15 pts).", "Разрешены только сверхлёгкие дразнящие касания (+15 очков).", bonusPoints = 15)
    )

    val miniGames = listOf(
        DuelMiniGame("mg_breath", "🌬️", "Breath Sync", "Синхронизация дыхания", "Inhale and exhale together in a slow 4-second rhythm until time runs out.", "Вдыхайте и выдыхайте вместе в медленном 4-секундном ритме до конца таймера.", 20, 25),
        DuelMiniGame("mg_stare", "👁️", "Unblinking Gaze", "Дуэль взглядов", "Look into each other's eyes without breaking contact or laughing.", "Смотрите друг другу в глаза, не отводя взгляд и не смеясь.", 25, 30),
        DuelMiniGame("mg_pulse", "💓", "Heartbeat Count", "Ритм пульса", "Find your partner's pulse and tap the rhythm gently on their wrist.", "Найдите пульс партнёра и мягко отстукивайте его ритм на запястье.", 20, 25),
        DuelMiniGame("mg_freeze", "❄️", "Statue Challenge", "Замри", "Active player stays completely motionless while opponent teases lightly.", "Активный игрок остаётся абсолютно неподвижным, пока соперник легко дразнит.", 25, 35),
        DuelMiniGame("mg_whisper", "💋", "Three Whispers", "Три шёпота", "Take turns whispering one desire or compliment before the timer ends.", "По очереди прошепчите друг другу одно желание или комплимент до конца таймера.", 20, 25),
        DuelMiniGame("mg_slow", "🐌", "Slow Motion", "Замедленная съёмка", "Every movement must be twice as slow as usual.", "Каждое движение должно быть вдвое медленнее обычного.", 25, 30),
        DuelMiniGame("mg_guess", "🎯", "Touch Guess", "Угадай касание", "Close eyes and guess which spot your partner will touch next.", "Закройте глаза и угадайте, к какой точке партнёр прикоснётся следующей.", 20, 25),
        DuelMiniGame("mg_countdown", "⏱️", "Edge Hold", "На грани", "Build tension smoothly and stop completely the instant the bell rings.", "Плавно наращивайте напряжение и полностью остановитесь по сигналу таймера.", 30, 40)
    )
}
