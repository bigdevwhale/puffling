package app.puffling

import app.puffling.data.OwnAff
import app.puffling.domain.Affirmations
import app.puffling.domain.Practices
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** How many phrases a session deals and how long a guided practice is (#8). */
class WordsTest {
    private val own = (1L..12L).map { OwnAff(id = it, text = "phrase $it", created = 0) }

    @Test fun aSessionHasAsManyPhrasesAsAsked() {
        for (n in listOf(3, 5, 10)) for (deck in listOf("mix", "own", "calm")) {
            val l = Affirmations.deal(deck, own, emptySet(), 100, n)
            assertEquals("$deck $n", n, l.size); assertEquals(n, l.distinctBy { it.id }.size)
        }
        // the mix is full without own or favourite phrases too
        assertEquals(5, Affirmations.deal("mix", emptyList(), emptySet(), 100, 5).size)
    }

    @Test fun allMeansTheWholeDeck() {
        assertEquals(12, Affirmations.deal("own", own, emptySet(), 100, 0).size)
        for (deck in listOf("own", "calm", "mix")) assertEquals(deck, Affirmations.size(deck, own, emptySet()), Affirmations.deal(deck, own, emptySet(), 100, 0).size)
        assertEquals(2, Affirmations.size("fav", own, setOf("u1", "calm:0")))
        assertEquals(2, Affirmations.deal("fav", own, setOf("u1", "calm:0"), 100, 0).size)
    }

    @Test fun ownPhrasesAreInTheMix() = assertTrue(Affirmations.deal("mix", own, emptySet(), 100, 5).count { it.own } >= 2)

    @Test fun aGuidedPracticeStretches() {
        val p = Practices.of("gratitude")
        assertEquals(p.guidedSecs, p.stretched(1.0).guidedSecs)
        assertEquals(p.guidedSecs * 2, p.stretched(2.0).guidedSecs)
        assertEquals(p.steps.size, p.stretched(.6).steps.size)
        assertTrue(p.stretched(.6).guidedSecs < p.guidedSecs)
    }
}
