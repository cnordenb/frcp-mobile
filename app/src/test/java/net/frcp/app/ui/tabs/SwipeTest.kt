package net.frcp.app.ui.tabs

import net.frcp.app.picker.SwipeKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class SwipeTest {
    private val travel = 120f
    private val otherKinds = listOf(SwipeKind.Undo, SwipeKind.Reroll, SwipeKind.Reset)

    @Test
    fun t194_swipeLeftDraws() {
        assertEquals(SwipeKind.Draw, swipeKind(true, -50f))
    }

    @Test
    fun t195_swipeRightUndoes() {
        assertEquals(SwipeKind.Undo, swipeKind(true, 50f))
    }

    @Test
    fun t196_swipeUpRerolls() {
        assertEquals(SwipeKind.Reroll, swipeKind(false, -50f))
    }

    @Test
    fun t197_swipeDownResets() {
        assertEquals(SwipeKind.Reset, swipeKind(false, 50f))
    }

    @Test
    fun t198_axisIsUnsettledWhileTheFingerIsWithinTheSlop() {
        assertNull(swipeAxis(6f, -8f, 10f))
    }

    @Test
    fun t199_axisSettlesSidewaysWhenTheFingerWentFurtherSideways() {
        assertEquals(true, swipeAxis(-12f, 5f, 10f))
    }

    @Test
    fun t200_axisSettlesUpAndDownWhenTheFingerWentFurtherThatWay() {
        assertEquals(false, swipeAxis(4f, 15f, 10f))
    }

    @Test
    fun t201_diagonalSwipeSettlesUpAndDown() {
        assertEquals(false, swipeAxis(11f, -11f, 10f))
    }

    @Test
    fun t202_drawSwipeTakesTheCurrentCivTowardsTheEdgeFadingItOut() {
        val moved = listOf(0f, 30f, 90f)
        val icons = moved.map { swipePlaces(SwipeKind.Draw, it, travel, false).first }
        assertEquals(moved.map { IconPlace(it, 1 - it / travel) }, icons)
    }

    @Test
    fun t203_otherSwipesFadeTheCurrentCivInPlace() {
        val icons = otherKinds.map { swipePlaces(it, 30f, travel, false).first }
        assertEquals(otherKinds.map { IconPlace(0f, 0.75f) }, icons)
    }

    @Test
    fun t204_atTheEndOfItsTravelTheNewCivIsInPlace() {
        val icons = SwipeKind.entries.map { swipePlaces(it, travel, travel, true).first }
        assertEquals(SwipeKind.entries.map { IconPlace(0f, 1f) }, icons)
    }

    @Test
    fun t205_liftedSwipeGlidesOnFromTheFingersSpeed() {
        assertEquals(200f, glideMillis(100f, 1f), 0.001f)
    }

    @Test
    fun t206_stoppedFingerGlidesFor350Milliseconds() {
        assertEquals(350f, glideMillis(100f, 0f), 0f)
    }

    @Test
    fun t207_fastFingerGlidesForAtLeast80Milliseconds() {
        assertEquals(80f, glideMillis(100f, 10f), 0f)
    }
}
