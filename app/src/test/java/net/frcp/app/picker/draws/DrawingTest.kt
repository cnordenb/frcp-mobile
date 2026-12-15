package net.frcp.app.picker.draws

import net.frcp.app.logic.CIVS
import net.frcp.app.logic.Draw
import net.frcp.app.logic.EDITIONS
import net.frcp.app.logic.idOf
import net.frcp.app.logic.makeState
import net.frcp.app.picker.ERROR_SOUND
import net.frcp.app.picker.SwipeKind
import net.frcp.app.picker.TestPicker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class DrawingTest {
    private fun wholePoolDrawn(edition: String, extra: Int = 0): TestPicker {
        val p = TestPicker(makeState(edition = edition))
        repeat(p.vm.view.pool.size + extra) { p.vm.draw() }
        return p
    }

    private fun emptyPool() = TestPicker(makeState(off = CIVS.map { it.name }))

    private fun emptyPoolDrawn() = emptyPool().also { it.vm.draw() }

    private fun noRandomSourceDrawn() = TestPicker(rng = null).also { it.vm.draw() }

    @Test
    fun t084_drawAfterAWholePoolStartsASecondRoundInEveryEdition() {
        assertEquals(EDITIONS.map { 2 }, EDITIONS.map { wholePoolDrawn(it, extra = 1).vm.view.state.log.size })
    }

    @Test
    fun t085_swipeLeftShowsTheCivItThenDraws() {
        val p = TestPicker()
        val shown = mutableListOf<Int?>()
        val drawn = mutableListOf<Int?>()
        repeat(CIVS.size * 2) {
            shown += p.vm.swipeCell(SwipeKind.Draw)
            p.vm.swipe(SwipeKind.Draw)
            drawn += p.current
        }
        assertEquals(shown, drawn)
    }

    @Test
    fun t086_drawFromAnEmptyPoolSaysThePoolIsEmpty() {
        assertEquals("Empty pool!", emptyPoolDrawn().vm.view.flash)
    }

    @Test
    fun t087_drawFromAnEmptyPoolSoundsTheError() {
        assertEquals(ERROR_SOUND, emptyPoolDrawn().lastSound)
    }

    @Test
    fun t088_emptyPoolMessageGoesWhenThePoolChanges() {
        val p = emptyPoolDrawn()
        p.vm.toggleCiv(idOf("Celts"))
        assertNull(p.vm.view.flash)
    }

    @Test
    fun t089_drawWithoutARandomSourceSaysWhy() {
        assertEquals("No random source", noRandomSourceDrawn().vm.view.flash)
    }
}
