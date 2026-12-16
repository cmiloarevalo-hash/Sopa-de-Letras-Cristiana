package app.sopadeletras.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MysteryJourneyTest {
    private fun field(text: String, name: String): String =
        Regex("\"$name\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1)
            ?: error("Falta $name")

    @Test fun everySceneHasADistinctAnswerAndWorksAtEverySize() {
        val json = File("src/main/assets/campaign/es-ES/mystery_journey_v2.json").readText()
        val scenes = Regex("""\{\s*"id":(.*?)\}""", RegexOption.DOT_MATCHES_ALL)
            .findAll(json).map { it.value }.toList()
        assertEquals(30, scenes.size)
        assertEquals(30, scenes.map { field(it, "id") }.distinct().size)
        assertEquals(30, scenes.map { field(it, "word") }.distinct().size)
        assertEquals(10, Regex("\"reflection\"").findAll(json).count())
        for (scene in scenes) {
            val id = field(scene, "id")
            val answer = field(scene, "word")
            val words = Regex("\"([A-Z]+)\"")
                .findAll(scene.substringAfter("\"words\": [").substringBefore("]"))
                .map { it.groupValues[1] }.toList()
            assertEquals(id, answer, words.joinToString("") { it.first().toString() })
            assertEquals(id, words.size, words.distinct().size)
            assertTrue(id, answer.length in 3..6 && words.all { it.length in 3..6 })
            for (n in listOf(6, 8, 10)) {
                val seed = (id.hashCode().toLong() shl 32) xor n.toLong()
                val puzzle = PuzzleGenerator.genCampaignMystery(
                    n, words, MysteryEntry(answer, field(scene, "clue"), field(scene, "ref")),
                    seed, Language.ES_FILL,
                )
                assertEquals(id, n, puzzle.n)
                assertEquals(id, words.toSet(), puzzle.words.map { it.word }.toSet())
                assertEquals(id, answer, puzzle.mystery?.word)
            }
        }
    }
}
