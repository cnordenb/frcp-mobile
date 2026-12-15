package net.frcp.app.ui.tabs

import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UiScrollBarTest {
    private val range = 600f
    private val free = 354f

    @Test
    fun t209_knobSitsHalfwayWhenTheLogIsScrolledHalfway() {
        assertEquals(177f, scrollKnobTop(300f, range, false, free), 0.001f)
    }

    @Test
    fun t210_knobReachesTheBottomOnceTheLogCannotScrollFurther() {
        assertEquals(free, scrollKnobTop(590f, range, true, free), 0f)
    }

    @Test
    fun t211_knobStaysAtTheTopOfALogThatDoesNotScroll() {
        assertEquals(0f, scrollKnobTop(0f, 0f, false, free), 0f)
    }

    @Test
    fun t212_draggingTheKnobDownFromTheTopScrollsInProportion() {
        assertEquals(300f, scrollForKnobDrag(0f, 177f, range, free), 0.001f)
    }

    @Test
    fun t213_pressOnTheTrackPagesByAtLeastALine() {
        assertEquals(20f, scrollPage(30f, 20f), 0f)
    }
}
