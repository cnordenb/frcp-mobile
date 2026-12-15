package net.frcp.app.picker.draws

import net.frcp.app.logic.CIVS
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
class VmResetTest {
    private fun resetBeforeADraw() = TestPicker().also { it.vm.reset() }

    private fun swipedDown() = drawnPicker(1).also { it.vm.swipe(SwipeKind.Reset) }

    private fun logCleared() = drawnPicker(CIVS.size + 2).also { it.vm.clearLog() }

    @Test
    fun t111_swipeDownShowsNothingBeforeADraw() {
        assertNull(TestPicker().vm.swipeCell(SwipeKind.Reset))
    }

    @Test
    fun t112_resetBeforeADrawIsSilent() {
        assertEquals(emptyList<String>(), resetBeforeADraw().sounds.played)
    }

    @Test
    fun t113_swipeDownShowsRandomAfterADraw() {
        val p = drawnPicker(1)
        assertEquals(p.vm.randomCell, p.vm.swipeCell(SwipeKind.Reset))
    }

    @Test
    fun t114_swipeDownLeavesNoDrawsThisRound() {
        assertEquals(0, swipedDown().vm.view.drawn)
    }

    @Test
    fun t115_swipeDownPlaysRandomsJingle() {
        assertEquals(jingleOf(null), swipedDown().lastSound)
    }

    @Test
    fun t116_clearingTheLogKeepsOneRound() {
        assertEquals(1, logCleared().vm.view.state.log.size)
    }

    @Test
    fun t117_clearingTheLogClearsUndo() {
        val p = logCleared()
        p.vm.undo()
        assertEquals(ERROR_SOUND, p.lastSound)
    }
}
