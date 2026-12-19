package app.puffling

import app.puffling.data.OwnPractice
import app.puffling.domain.Grow
import app.puffling.domain.Ph
import app.puffling.domain.Practices
import app.puffling.domain.toPractice
import app.puffling.ui.practice.BreathDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Patterns that grow from round to round: ties, what grows, the ladder, the tables, and what the pets make of them. */
class GrowTest {
    private fun own(pattern: String, minutes: Int = 5, ramp: Double = 0.0) = OwnPractice(1, "x", "b", "air", minutes = minutes, pattern = pattern, ramp = ramp).toPractice()

    @Test fun plainPatternsStayAsTheyWere() {
        val p = own("i4,h7,o8")
        assertNull(p.grow)
        assertEquals(listOf(4.0, 7.0, 8.0), p.lens(0))
        assertEquals(listOf(4.0, 7.0, 8.0), p.lens(50))
        assertEquals(0, p.rounds0)
        assertEquals(19.0, p.cycle, 1e-9)
        assertEquals("i4,h7,o8", Practices.code(p.pattern, p.grow))
    }

    @Test fun aTiedPhaseKeepsItsRatioWhileItsPhaseGrows() {
        // the hold always 7 s, the out-breath twice the in-breath, the in-breath from 4 to 8 s by half a second every two rounds
        val p = own("i4,h7,o2@0;g0;s0.5;n2;m8")
        assertEquals(listOf(4.0, 7.0, 8.0), p.lens(0))
        assertEquals(listOf(4.0, 7.0, 8.0), p.lens(1))
        assertEquals(listOf(4.5, 7.0, 9.0), p.lens(2))
        assertEquals(listOf(8.0, 7.0, 16.0), p.lens(100))
        assertTrue(p.longExhale)
    }

    @Test fun theWholeRoundGrowsInProportion() {
        val p = Practices.of("ratio")
        assertEquals(listOf(3.0, 6.0), p.lens(0))
        assertEquals(listOf(3.5, 7.0), p.lens(3))
        assertEquals(listOf(6.0, 12.0), p.lens(60))
        // a whole round with phases in seconds: the first leads, the rest keep their share
        val q = own("i4,h2,o6;ga;s1;n1;m8")
        assertEquals(listOf(6.0, 3.0, 9.0), q.lens(2))
    }

    @Test fun theCodeGoesRoundTrip() {
        val g = Grow(0, .5, 2, 8.0, ladder = true, rounds = 12)
        val code = Practices.code(Practices.parse("i4,h1.5@0,o2@0,e3"), g)
        assertEquals("i4,h1.5@0,o2@0,e3;g0;s0.5;n2;m8;l;c12", code)
        assertEquals(g, Practices.parseGrow(code))
        assertEquals(Grow(Grow.WHOLE, -1.0, 1, 0.0), Practices.parseGrow("i4,o8;ga;s-1;n1"))
        val l = Practices.parse(code)
        assertEquals(1.5, l[1].k, 1e-9); assertEquals(0, l[1].ref); assertEquals(3.0, l[3].secs, 1e-9)
    }

    @Test fun brokenTiesAreLetGo() {
        // tied to itself, to a missing phase, to a tied phase: all become plain seconds
        val l = Practices.parse("i2@0,o2@9,h1@3,e1@1")
        assertTrue(l.none { it.tied })
    }

    @Test fun aLimitBehindTheStartIsNoLimit() {
        val g = Grow(0, .5, 1, .5)
        assertEquals(4.0, g.at(4.0, 0), 1e-9)
        assertEquals(9.0, g.at(4.0, 10), 1e-9)
        assertEquals(0, g.span(4.0))
    }

    @Test fun aLadderGoesUpAndBackDownAndEnds() {
        val p = Practices.of("ladder")
        val sides = p.schedule.map { it[0] }
        assertEquals(listOf(4.0, 4.0, 5.0, 5.0, 6.0, 6.0, 7.0, 7.0, 8.0, 8.0, 7.0, 7.0, 6.0, 6.0, 5.0, 5.0, 4.0, 4.0), sides)
        assertEquals(18, p.rounds0)
        assertTrue("the seal still knows a box", p.box)
    }

    @Test fun theCo2TableKeepsTheHoldAndShortensTheRest() {
        val p = Practices.table("co2", 120)
        val s = p.schedule
        assertEquals(8, s.size)
        val hold = p.pattern.indexOfFirst { it.ph == Ph.HOLD }; val rest = p.pattern.indexOfFirst { it.ph == Ph.FREE }
        assertTrue(s.all { it[hold] == 60.0 })
        assertEquals(listOf(120.0, 105.0, 90.0, 75.0, 60.0, 45.0, 30.0, 15.0), s.map { it[rest] + it[rest + 1] })
    }

    @Test fun theO2TableLetsTheHoldGrow() {
        val p = Practices.table("o2", 120)
        val s = p.schedule
        val hold = p.pattern.indexOfFirst { it.ph == Ph.HOLD }
        assertEquals(8, s.size)
        assertEquals(50.0, s.first()[hold], 1e-9)
        assertEquals(95.0, s.last()[hold], 1e-9)
        assertTrue(s.zipWithNext().all { (a, b) -> b[hold] >= a[hold] })
    }

    @Test fun theOldGrowingOutBreathBecomesGrowth() {
        val p = own("i4,o8", ramp = .5)
        val g = p.grow!!
        assertEquals(1, g.what); assertEquals(.5, g.step, 1e-9); assertEquals(16.0, g.limit, 1e-9); assertEquals(5, g.every)
        assertEquals(listOf(4.0, 8.5), p.lens(5))
    }

    @Test fun petsJudgeTheWholeSessionNotTheFirstRound() {
        // starts at 12 breaths a minute, ends slow: slow on average over ten minutes
        val p = own("i2.5,o1@0;ga;s0.5;n1;m6", minutes = 10)
        assertEquals(listOf(2.5, 2.5), p.lens(0))
        assertTrue(p.slow)
        assertFalse(p.longExhale)
        assertFalse(own("i4,h4,o4,e5").box)
        assertTrue(own("i4,h4,o4,e4").box)
        assertTrue(Practices.of("exhale").longExhale)
    }

    @Test fun theDraftKeepsTiesSoundAsPhasesComeAndGo() {
        val d = BreathDraft(Practices.parse("i4,h1@0,o2@0"), Grow(0, .5, 1, 8.0))
        // tying the in-breath to the out-breath: the phases tied to it keep their seconds
        d.untie(2); d.tie(0, 2)
        assertEquals(listOf(4.0, 4.0, 8.0), d.now())
        assertFalse(d.phases[1].tied)
        assertEquals(Grow.NONE, d.what)
        // removing a phase others lean on: they keep their seconds, later ties shift down
        val e = BreathDraft(Practices.parse("e2,i4,o2@1"), null)
        e.remove(0)
        assertEquals(0, e.phases[1].ref)
        assertEquals(listOf(4.0, 8.0), e.now())
        e.remove(0)
        assertFalse(e.phases[0].tied); assertEquals(8.0, e.phases[0].secs, 1e-9)
    }
}
