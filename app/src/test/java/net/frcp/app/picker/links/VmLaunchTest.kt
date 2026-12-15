package net.frcp.app.picker.links

import net.frcp.app.logic.CIVS
import net.frcp.app.logic.Named
import net.frcp.app.logic.logic
import net.frcp.app.logic.makeState
import net.frcp.app.logic.namedLog
import net.frcp.app.picker.Dialog
import net.frcp.app.picker.ERROR_SOUND
import net.frcp.app.picker.Settings
import net.frcp.app.picker.TestPicker
import net.frcp.app.picker.sharedLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class VmLaunchTest {
    private fun visitedTwice(): TestPicker {
        val state = makeState(log = listOf(listOf(Named("Huns", 1, 56))))
        val p = TestPicker(state, Settings(newRoundOnVisit = true, drawOnLoad = true))
        repeat(2) { p.vm.onLaunch(null) }
        return p
    }

    private fun sharing() = TestPicker().also { p ->
        p.vm.setEdition("HD")
        for (c in CIVS.filter { logic.inEdition(it, "HD") && it.id % 4 == 0 }) p.vm.toggleCiv(c.id)
        repeat(3) { p.vm.draw() }
    }

    private fun opened(link: String) = TestPicker().also { it.vm.onLaunch(link) }

    private fun linkDialog() = TestPicker().also { it.vm.openLinkDialog() }

    private fun otherTextTried() = linkDialog().also { it.vm.openLinkText("hello") }

    private fun linkTextTaken() = linkDialog().also { it.vm.openLinkText("1B__________.KF") }

    @Test
    fun t126_openingTheAppTwiceStartsOneNewRound() {
        assertEquals(2, visitedTwice().vm.view.state.log.size)
    }

    @Test
    fun t127_openingTheAppTwiceDrawsOnceOnLoad() {
        assertEquals(1, visitedTwice().round.size)
    }

    @Test
    fun t128_drawOnLoadIsSilent() {
        assertEquals(emptyList<String>(), visitedTwice().sounds.played)
    }

    @Test
    fun t129_shareLinkOpensAtTheSameEditionInAnotherPicker() {
        assertEquals("HD", opened(sharedLink(sharing(), true)).vm.view.state.edition)
    }

    @Test
    fun t130_shareLinkOpensAtTheSamePoolInAnotherPicker() {
        val from = sharing()
        assertEquals(from.vm.view.pool, opened(sharedLink(from, true)).vm.view.pool)
    }

    @Test
    fun t131_openLinkDialogTurnsDownTextThatIsNotALink() {
        assertFalse(linkDialog().vm.openLinkText("hello"))
    }

    @Test
    fun t132_textThatIsNotALinkSoundsTheError() {
        assertEquals(ERROR_SOUND, otherTextTried().lastSound)
    }

    @Test
    fun t133_textThatIsNotALinkLeavesTheDialogOpen() {
        assertEquals(Dialog.OpenLink, otherTextTried().vm.dialog)
    }

    @Test
    fun t134_openLinkDialogTakesALinkWithoutItsAddress() {
        assertTrue(linkDialog().vm.openLinkText("1B__________.KF"))
    }

    @Test
    fun t135_linkTakenByTheDialogClosesIt() {
        assertNull(linkTextTaken().vm.dialog)
    }

    @Test
    fun t136_linkTakenByTheDialogLoads() {
        assertEquals(listOf(HD_ROUND), namedLog(linkTextTaken().vm.view.state))
    }
}
