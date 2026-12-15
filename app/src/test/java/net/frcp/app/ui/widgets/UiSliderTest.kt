package net.frcp.app.ui.widgets

import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UiSliderTest {
    private val imageWidth = 340f
    private val grooveStart = 32f
    @Test
    fun t187_sliderWithASingleValueKeepsItsKnobAtTheStart() {
        assertEquals(grooveStart / imageWidth, sliderKnobAt(5, 5, 5), 1e-6f)
    }

    @Test
    fun t188_fingerOnTheKnobReadsItsValueForEveryValueAndWidth() {
        val misread = listOf(240f, 340f, 1000f).flatMap { width ->
            (1..28).filter { v -> sliderValueAt(width * sliderKnobAt(v, 1, 28), width, 1, 28) != v }
                .map { v -> "$v at $width px" }
        }
        assertEquals(emptyList<String>(), misread)
    }

    @Test
    fun t189_fingerRightOfTheSliderReadsTheMaximum() {
        assertEquals(28, sliderValueAt(1000f, imageWidth, 1, 28))
    }
}
