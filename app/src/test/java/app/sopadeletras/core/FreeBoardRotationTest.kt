package app.sopadeletras.core

import org.junit.Assert.*
import org.junit.Test

class FreeBoardRotationTest {
    private val words = listOf(
        "ADAN", "SETH", "CAIN", "ABEL", "EDEN", "ARBOL", "ENOC", "TIERRA", "POLVO", "NOD",
        "COSTILLA", "QUERUBIN", "OFRENDA", "PASTOR", "REBAÑO", "DESTIERRO", "FIGUERA", "SIMIENTE",
        "SERPIENTE", "MANDATO", "LABRANZA", "VERGUENZA", "QUERELLA", "FRATRICIDIO", "CREACION", "ALIENTO",
    )

    @Test fun consecutiveBoardsKeepFullWordCountWithoutOverlapOrAmbiguousPaths() {
        for ((size, difficulty) in listOf(6 to Difficulty.HARD, 12 to Difficulty.HARD)) {
            val params = diffParams(size, difficulty)
            var previous = emptySet<String>()
            repeat(4) { round ->
                val bank = requireNotNull(freeBoardBank(words, previous, params))
                val puzzle = PuzzleGenerator.generate(params, bank, 94211L + round, Language.ES_FILL)
                val played = puzzle.words.map { it.word }.toSet()
                assertEquals(params.words, played.size)
                assertTrue(played.intersect(previous).isEmpty())
                assertTrue(played.all { PuzzleGenerator.countOccurrences(puzzle.letters, size, it) == 1 })
                if (params.requireCrossing) assertTrue(PuzzleGenerator.crossingWordCount(puzzle) >= 2)
                previous = played
            }
        }
    }

    @Test fun exhaustedPoolRequiresExplicitReplayAndNeverLeaksPreviousWords() {
        val params = diffParams(6, Difficulty.NORMAL)
        val bank = listOf("ADAN", "ABEL", "CAIN", "SETH", "EDEN", "SERPIENTE", "EDEN")
        val previous = setOf("ADAN", "ABEL")
        assertNull(freeBoardBank(bank, previous, params))
        assertEquals(listOf("ADAN", "ABEL", "CAIN", "SETH", "EDEN"), freeBoardBank(bank, emptySet(), params))
    }
}
