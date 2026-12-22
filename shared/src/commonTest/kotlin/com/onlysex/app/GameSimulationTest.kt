package com.onlysex.app

import com.onlysex.app.games.onlysex.data.dto.ContentDatabaseDto
import com.onlysex.app.games.onlysex.engine.PenaltySelector
import com.onlysex.app.games.onlysex.engine.TaskSelector
import com.onlysex.app.games.onlysex.engine.TurnManager
import com.onlysex.app.games.onlysex.model.GameTask
import com.onlysex.app.core.model.Gender
import com.onlysex.app.games.onlysex.model.Penalty
import com.onlysex.app.games.onlysex.model.Player
import com.onlysex.app.games.onlysex.ui.game.formatTaskText
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

expect fun readContentJsonText(): String

class GameSimulationTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun loadDatabase(): ContentDatabaseDto {
        val raw = readContentJsonText()
        return json.decodeFromString(raw)
    }

    @Test
    fun simulateAllModesLevelsAndGendersWithoutCrash() {
        val db = loadDatabase()
        assertEquals(600, db.tasks.size, "Ожидалось 600 заданий в content.json")
        assertEquals(80, db.penalties.size, "Ожидалось 80 penalty в content.json")
        assertEquals(8, db.totems.size, "Ожидалось 8 тотемов в content.json")

        val allToyIds = db.toys.map { it.toyId }.toSet()

        val configs = listOf(
            // Соло (1P)
            listOf(Player(1, Gender.MALE, "wolf")),
            listOf(Player(1, Gender.FEMALE, "panther")),
            listOf(Player(1, Gender.NON_BINARY, "fox")),
            // Пара (2P)
            listOf(Player(1, Gender.MALE, "wolf"), Player(2, Gender.FEMALE, "panther")),
            listOf(Player(1, Gender.FEMALE, "lion"), Player(2, Gender.FEMALE, "black_cat")),
            listOf(Player(1, Gender.MALE, "tiger"), Player(2, Gender.MALE, "rabbit")),
            listOf(Player(1, Gender.NON_BINARY, "snake"), Player(2, Gender.FEMALE, "fox")),
            // Тройка (3P)
            listOf(Player(1, Gender.MALE, "wolf"), Player(2, Gender.FEMALE, "panther"), Player(3, Gender.FEMALE, "fox")),
            listOf(Player(1, Gender.MALE, "lion"), Player(2, Gender.MALE, "tiger"), Player(3, Gender.FEMALE, "black_cat")),
            listOf(Player(1, Gender.FEMALE, "panther"), Player(2, Gender.FEMALE, "fox"), Player(3, Gender.FEMALE, "snake")),
            listOf(Player(1, Gender.NON_BINARY, "rabbit"), Player(2, Gender.MALE, "wolf"), Player(3, Gender.FEMALE, "lion"))
        )

        for (useRu in listOf(false, true)) {
            val tasks = db.tasks.filter { it.enabled }.map { t ->
                GameTask(
                    id = t.taskId, level = t.level, mode = t.mode,
                    scenarioType = t.scenarioType, participantCount = t.participantCount,
                    activeRole = t.activeRole, partner1Role = t.partner1Role, partner2Role = t.partner2Role,
                    activeGender = t.activeGender, partner1Gender = t.partner1Gender, partner2Gender = t.partner2Gender,
                    categoryId = t.categoryId, toyIds = t.toyIds.orEmpty().toSet(),
                    durationSeconds = t.durationSeconds, orgasmAllowed = t.orgasmAllowed,
                    text = if (useRu) t.textRu else t.textEn,
                    safetyNote = if (useRu) t.safetyNoteRu else t.safetyNoteEn
                )
            }
            val penalties = db.penalties.filter { it.enabled }.map { p ->
                Penalty(
                    id = p.penaltyId, intensityLevel = p.intensityLevel, mode = p.mode,
                    recipientCount = p.recipientCount, activeGender = p.activeGender,
                    partner1Gender = p.partner1Gender, partner2Gender = p.partner2Gender,
                    categoryId = p.categoryId, toyIds = p.toyIds.orEmpty().toSet(),
                    durationSeconds = p.durationSeconds,
                    text = if (useRu) p.textRu else p.textEn,
                    safetyNote = if (useRu) p.safetyNoteRu else p.safetyNoteEn
                )
            }

            for (toySet in listOf(emptySet(), allToyIds)) {
                for (players in configs) {
                    var activeIdx = TurnManager.randomFirstPlayer(players.size)
                    for (level in 1..5) {
                        val usedIds = mutableSetOf<String>()
                        var lastId: String? = null

                        // Прогоняем 40 ходов на каждом уровне (включая сброс цикла!)
                        repeat(40) {
                            if (players.size > 1) {
                                val penOptions = PenaltySelector.selectOptions(
                                    penalties = penalties,
                                    players = players,
                                    activePlayerIndex = activeIdx,
                                    intensityLevel = level,
                                    availableToyIds = toySet
                                )
                                assertTrue(
                                    penOptions.isNotEmpty(),
                                    "Нет penalty для mode=${players.size}, level=$level, toys=${toySet.isNotEmpty()}"
                                )
                                val assigned = PenaltySelector.assignRecipients(
                                    penalty = penOptions.first(),
                                    players = players,
                                    activePlayerIndex = activeIdx
                                )
                                assertNotNull(assigned, "Не удалось назначить получателя penalty")
                            }

                            val selected = TaskSelector.select(
                                tasks = tasks,
                                players = players,
                                activePlayerIndex = activeIdx,
                                intensityLevel = level,
                                availableToyIds = toySet,
                                usedTaskIds = usedIds,
                                lastTaskId = lastId
                            )
                            assertNotNull(
                                selected,
                                "Не найдено задание для mode=${players.size}, level=$level, toys=${toySet.isNotEmpty()}, genders=${players.map { it.gender }}"
                            )

                            if (selected.startsNewCycle) {
                                usedIds.clear()
                            }
                            usedIds.add(selected.task.id)
                            lastId = selected.task.id

                            val p1Name = if (selected.partner1Index >= 0) "Totem_${selected.partner1Index}" else ""
                            val p2Name = selected.partner2Index?.let { "Totem_$it" }
                            val formatted = formatTaskText(
                                text = selected.task.text,
                                partner1Name = p1Name,
                                partner2Name = p2Name,
                                partner1Role = selected.task.partner1Role,
                                partner2Role = selected.task.partner2Role
                            )
                            assertTrue(formatted.isNotBlank(), "Пустой текст задания ${selected.task.id}")

                            activeIdx = TurnManager.nextPlayerIndex(activeIdx, players.size)
                        }
                    }
                }
            }
        }
    }
}
