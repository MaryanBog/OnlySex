package com.onlysex.app.games.onlysex

import com.onlysex.app.core.model.Gender
import com.onlysex.app.games.onlysex.engine.*
import com.onlysex.app.games.onlysex.model.*
import kotlin.test.*

class PenaltyRegressionTest {
    private val players = listOf(Player(1, Gender.MALE), Player(2, Gender.FEMALE), Player(3, Gender.NON_BINARY))
    private fun penalty(id: String, category: String = "a") = Penalty(id, 1, 2, 1, "any", "any", null, category, emptySet(), null, "Test", null)

    @Test fun filtersLevelGenderAndToys() {
        val p = penalty("ok")
        val options = PenaltySelector.selectOptions(listOf(p, p.copy(id = "level", intensityLevel = 3),
            p.copy(id = "gender", activeGender = "female"), p.copy(id = "toy", toyIds = setOf("x")),
            p.copy(id = "recipient", partner1Gender = "male")), players.take(2), 0, 1, emptySet())
        assertEquals(listOf(p), options)
    }

    @Test fun prefersDistinctCategories() {
        val options = PenaltySelector.selectOptions(listOf(penalty("a"), penalty("b"), penalty("c", "b"), penalty("d", "c")), players, 0, 1, emptySet())
        assertEquals(3, options.size)
        assertEquals(3, options.map { it.categoryId }.toSet().size)
    }

    @Test fun fillsOptionsWithoutRepeats() {
        val options = PenaltySelector.selectOptions((1..5).map { penalty(it.toString()) }, players, 0, 1, emptySet())
        assertEquals(3, options.size)
        assertEquals(3, options.map { it.id }.toSet().size)
    }

    @Test fun recipientsRespectRolesAndNeverIncludeActivePlayer() {
        val p = penalty("trio").copy(mode = 3, recipientCount = 2, partner1Gender = "female")
        repeat(20) {
            val result = assertNotNull(PenaltySelector.assignRecipients(p, players, 0))
            assertEquals(1, result.recipient1Index)
            assertEquals(2, result.recipient2Index)
        }
        assertNull(PenaltySelector.assignRecipients(p, players.take(2), 0))
    }

    @Test fun invalidInputsAreSafe() {
        val p = penalty("a")
        assertTrue(PenaltySelector.selectOptions(listOf(p), emptyList(), 0, 1, emptySet()).isEmpty())
        assertTrue(PenaltySelector.selectOptions(listOf(p), players, 0, 1, emptySet(), -1).isEmpty())
        assertNull(PenaltySelector.assignRecipients(p, players, -1))
        assertFailsWith<IllegalArgumentException> { TurnManager.nextPlayerIndex(-1, 2) }
        assertNull(TaskSelector.select(emptyList(), emptyList(), 0, 1, emptySet(), emptySet(), null))
    }
}
