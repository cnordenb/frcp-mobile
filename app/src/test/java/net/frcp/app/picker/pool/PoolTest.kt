package net.frcp.app.picker.pool

import net.frcp.app.device.UiSound
import net.frcp.app.logic.CIVS
import net.frcp.app.logic.idOf
import net.frcp.app.logic.logic
import net.frcp.app.logic.makeState
import net.frcp.app.picker.TestPicker
import net.frcp.app.picker.uiSound
import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

fun civsOf(dlcs: Collection<String>) = CIVS.filter { it.dlc in dlcs }.map { it.id }

fun civsInEdition(ed: String) = CIVS.filter { logic.inEdition(it, ed) }.map { it.id }

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PoolTest {
    private val celts = idOf("Celts")

    private fun celtsToggled(times: Int) = TestPicker().also { p -> repeat(times) { p.vm.toggleCiv(celts) } }

    @Test
    fun t152_togglingACivSoundsTheClick() {
        assertEquals(uiSound(UiSound.Click), celtsToggled(1).lastSound)
    }

    @Test
    fun t153_disableAllTurnsEveryCivOff() {
        val p = TestPicker(makeState(edition = "HD"))
        p.vm.disableAll()
        assertEquals(emptyList<Int>(), p.vm.view.pool)
    }

    @Test
    fun t154_enableAllTurnsOnTheEditionsCivs() {
        val p = TestPicker(makeState(edition = "HD"))
        p.vm.disableAll()
        p.vm.enableAll()
        assertEquals(civsInEdition("HD"), p.vm.view.pool)
    }
}
