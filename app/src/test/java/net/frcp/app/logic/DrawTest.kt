package net.frcp.app.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class DrawTest {
    private val most = 1000
    private val twenty = (0..19).toList()

    private fun play(s: PickerState, f: Freshness, rng: MersenneTwister, n: Int): List<Int> {
        val picker = Picker(rng)
        return List(n) {
            val id = picker.next(logic.drawCandidates(s, f))!!
            logic.recordDraw(s, id)
            id
        }
    }

    private fun twoCivs() = makeState(edition = "AOK", off = allBut("Britons", "Celts"))

    private fun staleDraws(freshN: Int): List<String> {
        val s = makeState()
        val size = logic.poolIds(s).size
        val n = minOf(freshN, logic.freshMax(size))
        val draws = play(s, Freshness(true, freshN), seeded(), size * 30)
        return (size until draws.size step size).flatMap { start ->
            (0 until n).filter { j -> draws[start + j] in draws.subList(start - (n - j), start) }
                .map { j -> "freshness $freshN: draw ${j + 1} of the round starting at $start" }
        }
    }

    private fun picks(trials: Int, then: (Picker) -> Int?): List<Int?> {
        val rng = seeded()
        return List(trials) { then(Picker(rng)) }
    }

    private fun joining(picker: Picker): Int? {
        picker.next((0..9).toList())
        return picker.next((0..14).toList())
    }

    private fun dropping(picker: Picker): Int? {
        picker.next((0..14).toList())
        return picker.next((0..9).toList())
    }

    private fun chiSquareOf(picked: List<Int?>, ids: IntRange) =
        chiSquare(ids.associateWith { id -> picked.count { it == id } })

    private fun unevenness(picked: List<Int?>, ids: IntRange) =
        chiSquareOf(picked, ids) / chiSquareLimit(ids.count() - 1)

    private fun movedPicks(change: (List<Int>, Int) -> List<Int>): Int {
        val rng = seeded()
        return (1..200).count {
            val picker = Picker(rng)
            val id = picker.next(twenty)!!
            picker.next(change(twenty, id)) != id
        }
    }

    @Test
    fun t035_mersenneTwisterGivesTheReferenceOutputsForASeedArray() {
        val mt = MersenneTwister(intArrayOf(0x123, 0x234, 0x345, 0x456))
        val reference = listOf(1067595299L, 955945823L, 477289528L, 4107218783L, 4228976476L)
        assertEquals(reference, List(5) { mt.nextUint32() })
    }

    @Test
    fun t036_mersenneTwistersRangeOfOneGivesThatNumber() {
        assertEquals(4, seeded().int(4, 4))
    }

    @Test
    fun t037_mersenneTwisterRefusesARangeTurnedAround() {
        assertTrue(runCatching { seeded().int(5, 4) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun t038_freshnessKeepsTheNewestCivsOutOfTheNextRoundsFirstDraws() {
        assertEquals(emptyList<String>(), listOf(1, 5, most).flatMap(::staleDraws))
    }

    @Test
    fun t039_withoutFreshnessARoundCanStartWithTheLastCiv() {
        val draws = play(twoCivs(), Freshness(false, most), seeded(), 400)
        assertTrue(draws.zipWithNext().any { (a, b) -> a == b })
    }

    @Test
    fun t040_withFreshnessAPoolOfTwoCivsTakesTurns() {
        val draws = play(twoCivs(), Freshness(true, most), seeded(), 400)
        assertTrue(draws.zipWithNext().all { (a, b) -> a != b })
    }

    @Test
    fun t041_nextDrawStaysAnEvenPickWhenCivsJoin() {
        assertTrue("uneven picks", unevenness(picks(30000, ::joining), 0..14) < 1.0)
    }

    @Test
    fun t042_nextDrawStaysAnEvenPickWhenCivsDropOut() {
        assertTrue("uneven picks", unevenness(picks(20000, ::dropping), 0..9) < 1.0)
    }

    @Test
    fun t043_nextDrawStaysPutWhenOtherCivsDropOut() {
        assertEquals(0, movedPicks { from, id -> from.filter { it == id || it % 2 == id % 2 } })
    }

    @Test
    fun t044_theMostFreshnessIsHalfThePoolInEveryEdition() {
        val pools = EDITIONS.map { logic.editionTotal(it) }
        assertEquals(pools.map { it / 2 }, pools.map { logic.freshLimit(it, most) })
    }
}
