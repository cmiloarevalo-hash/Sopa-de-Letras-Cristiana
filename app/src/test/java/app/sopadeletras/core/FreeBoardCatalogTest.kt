package app.sopadeletras.core

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class FreeBoardCatalogTest {
    @Test fun shippedCatalogCanBuildTwoFullDisjointBoardsForEverySetting() {
        val json = File("src/main/assets/campaign/es-ES/thematic_words_v2.json").readText(Charsets.UTF_8)
        val worldPattern = Regex(""""([a-z]+)"\s*:\s*\[([^\]]*)\]""")
        val wordPattern = Regex(""""word"\s*:\s*"([^"]+)"""")
        val worlds = worldPattern.findAll(json).associate { world ->
            world.groupValues[1] to wordPattern.findAll(world.groupValues[2]).map { it.groupValues[1] }.toList()
        }
        assertEquals(10, worlds.size)
        assertTrue("Missing named repro themes", "origenes" in worlds && "creacion" in worlds)
        for ((category, words) in worlds) {
            for (size in listOf(6, 8, 10, 12)) for (difficulty in Difficulty.entries) {
                val params = diffParams(size, difficulty)
                val id = "$category/${size}x$size/$difficulty"
                val firstPool = requireNotNull(freeBoardBank(words, emptySet(), params)) { id }
                assertTrue("$id cannot guarantee a full second pool", firstPool.size >= 2 * params.words)
                var previous = emptySet<String>()
                repeat(2) { round ->
                    val bank = requireNotNull(freeBoardBank(words, previous, params)) { "$id round $round" }
                    val seed = (category.hashCode().toLong() * 1009L) + (size * 31L) + difficulty.ordinal + round
                    val puzzle = runCatching {
                        PuzzleGenerator.generate(params, bank, seed, Language.ES_FILL)
                    }.getOrElse { throw AssertionError("$id round $round", it) }
                    val shown = puzzle.words.map { it.word }.toSet()
                    assertEquals("$id round $round", params.words, shown.size)
                    assertTrue("$id repeated words: ${seenAgain(shown, previous)}", shown.intersect(previous).isEmpty())
                    assertTrue("$id ambiguous path", shown.all {
                        PuzzleGenerator.countOccurrences(puzzle.letters, size, it) == 1
                    })
                    if (params.requireCrossing) {
                        assertTrue("$id must keep real crossings", PuzzleGenerator.crossingWordCount(puzzle) >= 2)
                    }
                    previous = shown
                }
            }
        }
    }

    private fun seenAgain(current: Set<String>, previous: Set<String>): Set<String> =
        current.intersect(previous)
}
