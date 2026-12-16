package app.sopadeletras.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MysteryJourneyTest {
    private fun field(text: String, name: String): String =
        Regex("\"$name\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1)
            ?: error("Falta $name")

    @Test fun campaignAnswersDoNotRepeatAcrossEitherMode() {
        val base = File("src/main/assets/campaign/es-ES")
        val free = File(base, "mystery_journey_v2.json").readText()
        val campaign = File(base, "levels-v1.json").readText().replace("\r\n", "\n")
        val campaignMysteries = campaign.split("\n    {\n")
            .filter { "\"kind\": \"MISTERIOSO\"" in it }
        assertEquals(10, campaignMysteries.size)
        val freeAnswers = Regex("""\{\s*"id":(.*?)\}""", RegexOption.DOT_MATCHES_ALL)
            .findAll(free).map { field(it.value, "word") }.toSet()
        val campaignAnswers = campaignMysteries.map { level ->
            val mystery = level.substringAfter("\"mystery\": {")
            val answer = field(mystery, "word")
            assertEquals(answer, field(mystery, "initialsRule"))
            assertTrue(field(mystery, "reference").isNotBlank())
            answer
        }
        assertEquals(10, campaignAnswers.toSet().size)
        assertTrue("A campaign answer repeats a free mystery", campaignAnswers.none { it in freeAnswers })
    }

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
                val seed = id.hashCode().toLong() * 1009L + n
                val puzzle = runCatching {
                    PuzzleGenerator.genCampaignMystery(
                        n, words, MysteryEntry(answer, field(scene, "clue"), field(scene, "ref")),
                        seed, Language.ES_FILL,
                    )
                }.getOrElse { cause ->
                    throw AssertionError("No se pudo crear $id en ${n}x$n (seed=$seed)", cause)
                }
                assertEquals(id, n, puzzle.n)
                assertEquals(id, words.toSet(), puzzle.words.map { it.word }.toSet())
                assertEquals(id, answer, puzzle.mystery?.word)
            }
        }
    }
}
