package net.frcp.app.picker.draws

import net.frcp.app.picker.ERROR_SOUND
import net.frcp.app.picker.SwipeKind
import net.frcp.app.picker.TestPicker
import net.frcp.app.picker.drawnPicker
import net.frcp.app.picker.jingleOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class VmUndoTest {
    private fun undoneAndRedone(): Pair<TestPicker, List<Int>> {
        val p = drawnPicker(3)
        val three = p.round
        p.vm.reset()
        repeat(2) { p.vm.undo() }
        repeat(2) { p.vm.redo() }
        return p to three
    }

    private fun drawnAfterUndo() = drawnPicker(2).also { p ->
        p.vm.undo()
        p.vm.draw()
    }

    private fun undone(draws: Int, undos: Int) = drawnPicker(draws).also { p -> repeat(undos) { p.vm.undo() } }

    @Test
    fun t099_undoTakesBackAReset() {
        val p = drawnPicker(3)
        val three = p.round
        p.vm.reset()
        p.vm.undo()
        assertEquals(three, p.round)
    }

    @Test
    fun t100_undoPlaysTheJingleOfTheCivItGoesBackTo() {
        val p = drawnPicker(3)
        val second = p.round[1]
        p.vm.undo()
        assertEquals(jingleOf(second), p.lastSound)
    }

    @Test
    fun t101_redoneStepsAreSaved() {
        val (p, three) = undoneAndRedone()
        assertEquals(listOf(three, emptyList()), p.saved!!.log.map { r -> r.map { it.id } })
    }

    @Test
    fun t102_redoAfterANewDrawSoundsTheError() {
        val p = drawnAfterUndo()
        p.vm.redo()
        assertEquals(ERROR_SOUND, p.lastSound)
    }

    @Test
    fun t103_undoPastTwoHundredStepsChangesNothing() {
        assertEquals(10, undone(draws = 210, undos = 201).totalDraws)
    }

    @Test
    fun t104_swipeRightShowsTheCivUndoGoesBackTo() {
        val p = drawnPicker(2)
        assertEquals(p.round[0], p.vm.swipeCell(SwipeKind.Undo))
    }

    @Test
    fun t105_swipeRightUndoes() {
        val p = drawnPicker(2)
        val first = p.round[0]
        p.vm.swipe(SwipeKind.Undo)
        assertEquals(first, p.current)
    }

    @Test
    fun t106_swipeRightShowsRandomBeforeTheFirstDraw() {
        val p = drawnPicker(1)
        assertEquals(p.vm.randomCell, p.vm.swipeCell(SwipeKind.Undo))
    }

    @Test
    fun t107_swipeRightShowsNothingWithNothingToUndo() {
        assertNull(TestPicker().vm.swipeCell(SwipeKind.Undo))
    }
}
