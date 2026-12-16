package app.sopadeletras.data

import org.junit.Assert.assertEquals
import org.junit.Test

class BiblePassageTest {
    private val books = listOf(BibleBook("GEN", "Genesis", 50), BibleBook("LUK", "San Lucas", 24))

    @Test fun sameChapterRangesCarryTheirEndToTheReader() {
        for (dash in listOf('-', '\u2013', '\u2014', '\u2011', '\u2212')) {
            assertEquals(BibleLocation("LUK", 1, 26, 27), parseBibleLocation("Lucas 1:26${dash}27", books))
        }
        assertEquals(BibleLocation("LUK", 1, 26, 27), parseBibleLocation("San Lucas 1:26 - 27; Juan 1:1", books))
    }

    @Test fun plainReferencesAndCrossChapterRangesRetainTheExistingStartBehavior() {
        assertEquals(BibleLocation("LUK", 2), parseBibleLocation("Lucas 2", books))
        assertEquals(BibleLocation("LUK", 1, 27), parseBibleLocation("Lucas 1:27", books))
        assertEquals(BibleLocation("LUK", 1, 26), parseBibleLocation("Lucas 1:26-2:7", books))
        assertEquals(BibleLocation("LUK", 1, 27), parseBibleLocation("Lucas 1:27-26", books))
        assertEquals(BibleLocation("GEN", 1), parseBibleLocation("desconocido 3:4", books))
    }
}
