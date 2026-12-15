package net.frcp.app.ui.tabs

import net.frcp.app.logic.EDITIONS
import net.frcp.app.logic.logic
import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PoolTabTest {
    private val newest = EDITIONS.maxBy { logic.editionInfo.getValue(it).year }

    @Test
    fun t204_gridHasAsManyCivsToARowAsAsked() {
        val sizes = (3..8).map { n -> civGrid(logic, newest, n).dropLast(1).map { it.size }.distinct() }
        assertEquals((3..8).map { listOf(it) }, sizes)
    }

    @Test
    fun t205_everyCivKeepsItsPlaceInEveryEditionAndNewerCivsLeaveTheirsEmpty() {
        val misplaced = EDITIONS.flatMap { ed ->
            civGrid(logic, ed, 4).flatten().withIndex()
                .filter { (i, c) -> c != logic.displayOrder[i].takeIf { logic.inEdition(it, ed) } }
                .map { (i, _) -> "$ed, place $i" }
        }
        assertEquals(emptyList<String>(), misplaced)
    }

    @Test
    fun t206_hiddenDlcTogglesAreTogglesTheDataHas() {
        val toggles = EDITIONS.flatMap { logic.editionInfo.getValue(it).dlcToggles }
        assertEquals(emptyList<String>(), HIDDEN_DLC_TOGGLES.filter { it !in toggles })
    }

    @Test
    fun t207_eachEditionsShownDlcTogglesFitInThreeRowsOfTwo() {
        val crowded = EDITIONS.filter { (shownDlcToggles(logic.editionInfo.getValue(it)).size + 1) / 2 > 3 }
        assertEquals(emptyList<String>(), crowded)
    }

    @Test
    fun t208_pinchKeepsTheCivTilesToARowWithinThreeAndEight() {
        val rows = listOf(3 to 10f, 8 to 0.1f).map { (start, zoom) -> pinchedTilesARow(start, zoom) }
        assertEquals(listOf(3, 8), rows)
    }
}
