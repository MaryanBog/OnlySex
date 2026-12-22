package com.onlysex.app.games.onlysex

import com.onlysex.app.core.model.Gender
import com.onlysex.app.games.onlysex.engine.*
import com.onlysex.app.games.onlysex.model.*
import kotlin.test.*

class OnlySexEngineTest {
    private val players = listOf(Player(1, Gender.MALE), Player(2, Gender.FEMALE))
    private fun task(id: String) = GameTask(id, 1, 2, "test", 2, "active", "partner", null,
        "any", "any", null, "test", emptySet(), null, false, "Test", null)

    private fun select(tasks: List<GameTask>, used: Set<String> = emptySet(), last: String? = null) =
        TaskSelector.select(tasks, players, 0, 1, emptySet(), used, last)

    @Test fun turnOrderWrapsInEveryMode() {
        for (count in 1..3) {
            repeat(30) { assertTrue(TurnManager.randomFirstPlayer(count) in 0 until count) }
            for (index in 0 until count) assertEquals((index + 1) % count, TurnManager.nextPlayerIndex(index, count))
        }
        assertFailsWith<IllegalArgumentException> { TurnManager.randomFirstPlayer(0) }
        assertFailsWith<IllegalArgumentException> { TurnManager.nextPlayerIndex(0, 4) }
    }

    @Test fun incompatibleTasksAreExcluded() {
        val base = task("a")
        assertNull(select(listOf(base.copy(level = 2), base.copy(mode = 3),
            base.copy(toyIds = setOf("toy")), base.copy(activeGender = "female"),
            base.copy(partner1Gender = "male"))))
        val selected = assertNotNull(select(listOf(base)))
        assertEquals(0, selected.activePlayerIndex)
        assertEquals(1, selected.partner1Index)
        assertNull(selected.partner2Index)
    }

    @Test fun unusedTasksAndNewCycle() {
        val tasks = listOf(task("a"), task("b"))
        val unused = assertNotNull(select(tasks, setOf("a"), "a"))
        assertEquals("b", unused.task.id)
        assertFalse(unused.startsNewCycle)
        val next = assertNotNull(select(tasks, setOf("a", "b"), "b"))
        assertEquals("a", next.task.id)
        assertTrue(next.startsNewCycle)
        assertTrue(assertNotNull(select(tasks.take(1), setOf("a"), "a")).startsNewCycle)
    }
}
