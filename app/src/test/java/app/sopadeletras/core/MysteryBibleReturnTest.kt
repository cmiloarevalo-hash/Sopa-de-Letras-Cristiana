package app.sopadeletras.core

import app.sopadeletras.ui.game.MysteryUiState
import org.junit.Assert.*
import org.junit.Test

class MysteryBibleReturnTest {
    private val puzzle = Puzzle(6, emptyList(), emptyList(), null, 19)
    private val progress = MysteryUiState(puzzle, found = mapOf("MADRE" to 0), elapsed = 17, hintsUsed = 1)

    @Test fun readerStopsTimerWithoutOpeningPauseAndBackRestoresSamePuzzle() {
        val reading = progress.copy(readingBible = true)
        assertTrue(progress.timerRunning)
        assertFalse(reading.timerRunning)
        assertFalse(reading.pauseOnBackground)
        assertFalse(reading.paused)
        val back = reading.copy(readingBible = false)
        assertEquals(progress, back)
        assertTrue(back.timerRunning)
        assertSame(puzzle, back.puzzle)
    }

    @Test fun returnDoesNotOverrideIntentionalPauseGuessOrVictory() {
        for (state in listOf(progress.copy(paused = true), progress.copy(sheetOpen = true), progress.copy(victory = true))) {
            val back = state.copy(readingBible = true).copy(readingBible = false)
            assertEquals(state, back)
            assertFalse(back.timerRunning)
        }
    }
}
