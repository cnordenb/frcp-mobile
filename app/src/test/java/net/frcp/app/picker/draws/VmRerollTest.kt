package net.frcp.app.picker.draws

import net.frcp.app.logic.Draw
import net.frcp.app.picker.ERROR_SOUND
import net.frcp.app.picker.SwipeKind
import net.frcp.app.picker.TestPicker
import net.frcp.app.picker.drawnPicker
import net.frcp.app.picker.jingleOf
import net.frcp.app.picker.onlyCiv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class VmRerollTest {
    private class Rerolled(val p: TestPicker, val before: List<Draw>) {
        val after get() = p.vm.view.state.log.last()
    }

    private fun rerolled(): Rerolled {
        val p = drawnPicker(3)
        val before = p.vm.view.state.log.last().toList()
        p.vm.swipe(SwipeKind.Reroll)
        return Rerolled(p, before)
    }

    private fun rerolledAfterUndo() = drawnPicker(3).also { p ->
        p.vm.undo()
        p.vm.reroll()
    }

    private fun oneCivDrawn() = TestPicker(onlyCiv("Celts")).also { it.vm.draw() }

    private fun oneCivRerolled() = oneCivDrawn().also { it.vm.reroll() }

    @Test
    fun t108_swipeUpShowsTheCivItSwapsIn() {
        val p = drawnPicker(3)
        val shown = p.vm.swipeCell(SwipeKind.Reroll)
        p.vm.swipe(SwipeKind.Reroll)
        assertEquals(shown, p.current)
    }

    @Test
    fun t109_rerollCountsNoOtherDraw() {
        val r = rerolled()
        assertEquals(r.before.last().k, r.after.last().k)
    }

    @Test
    fun t110_rerolledCivCanStillComeUpThisRound() {
        val r = rerolled()
        assertTrue(r.before.last().id in r.p.vm.view.remaining)
    }

    @Test
    fun t111_rerollPlaysTheNewCivsJingle() {
        val p = rerolled().p
        assertEquals(jingleOf(p.current), p.lastSound)
    }

    @Test
    fun t112_redoAfterARerollSoundsTheError() {
        val p = rerolledAfterUndo()
        p.vm.redo()
        assertEquals(ERROR_SOUND, p.lastSound)
    }

    @Test
    fun t113_swipeUpShowsNothingBeforeADraw() {
        assertNull(TestPicker().vm.swipeCell(SwipeKind.Reroll))
    }

    @Test
    fun t114_rerollWithNoOtherCivSoundsTheError() {
        assertEquals(ERROR_SOUND, oneCivRerolled().lastSound)
    }
}
