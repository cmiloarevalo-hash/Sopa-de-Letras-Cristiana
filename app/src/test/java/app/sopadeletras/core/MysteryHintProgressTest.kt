package app.sopadeletras.core

import app.sopadeletras.ui.game.mysteryWordHintPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MysteryHintProgressTest {
    @Test fun progressivelyMarksOnlyTheSelectedBoardWord() {
        val target = listOf(21, 20, 19, 18, 17)
        val finalMysteryCells = setOf(0, 3, 10, 11, 12)
        assertEquals(listOf(21), mysteryWordHintPath(target, 1))
        assertEquals(listOf(21, 20), mysteryWordHintPath(target, 2))
        assertEquals(target, mysteryWordHintPath(target, 3))
        for (stage in 1..3) {
            assertTrue(mysteryWordHintPath(target, stage).none { it in finalMysteryCells })
        }
    }
}
