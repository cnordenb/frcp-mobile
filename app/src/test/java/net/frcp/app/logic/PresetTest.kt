package net.frcp.app.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class PresetTest {
    private val emptyLog = listOf(emptyList<Draw>())
    private val anyOrder = "EditionState:\nHD\nDrawnCivs:\nBritons\nWu\nCivStates:\nCelts 0\n\nDrawnCivs:\nFranks\n"
    private val unknownParts = "EditionState:\nXX\nDrawnCivs:\nCelts\nNonsense\nCelts\nFranks\n"

    private fun preset(name: String) = fixture("presets/$name")
    private fun loaded(text: String) = logic.emptyState().also { logic.applyPreset(it, logic.parsePreset(text)!!) }

    private fun section(text: String, header: String): List<String> {
        val lines = text.split("\r\n")
        val at = lines.indexOf(header)
        return if (at < 0) emptyList() else lines.drop(at + 1).takeWhile { it.isNotEmpty() && !it.endsWith(":") }
    }

    private fun mixedState() = makeState(
        edition = "HD",
        off = listOf("Celts"),
        log = listOf(listOf(Named("Huns", 1, 30), Named("Celts", 2, 31), Named("Franks", 2, 30))),
    )

    private fun savedWithoutHistory() = logic.presetText(mixedState(), false)

    @Test
    fun t045_olderDesktopPresetStillHasItsOldCivNames() {
        val text = preset("desktop-v1.3.2.txt")
        assertTrue("Incas 1" in text && "Mayans 1" in text)
    }

    @Test
    fun t046_roundStartPresetsEarlierHistoryMakesARoundWithoutCounts() {
        val expected = listOf(
            listOf(Named("Huns", 0, 0), Named("Franks", 0, 0), Named("Teutons", 0, 0)),
            listOf(Named("Celts", 1, CIVS.size - 2), Named("Mongols", 2, CIVS.size - 2)),
        )
        assertEquals(expected, namedLog(loaded(preset("round-start.txt"))))
    }

    @Test
    fun t047_desktopPresetSavesBackByteForByte() {
        val text = preset("round-start.txt")
        assertEquals(text, logic.presetText(loaded(text), true))
    }

    @Test
    fun t048_savedPresetListsThisRoundsDrawsOfCivsThatAreOn() {
        assertEquals(listOf("Huns", "Franks"), section(savedWithoutHistory(), "DrawnCivs:"))
    }

    @Test
    fun t049_savedPresetHasNoHistoryWithFreshnessOff() {
        assertFalse("ContfreshCivArray:" in savedWithoutHistory())
    }

    @Test
    fun t050_savedPresetsHistoryHoldsTheNewestCivsThatCouldSitOut() {
        val past = CIVS.mapIndexed { i, c -> Named(c.name, i + 1, CIVS.size) }
        val round = listOf(Named("Celts", 1, CIVS.size), Named("Franks", 2, CIVS.size))
        val s = makeState(log = listOf(past, round))
        val earlier = past.map { it.name }.filter { it != "Celts" && it != "Franks" }.takeLast(CIVS.size / 2 - 2)
        assertEquals(earlier + listOf("Celts", "Franks"), section(logic.presetText(s, true), "ContfreshCivArray:"))
    }

    @Test
    fun t051_presetIsReadToTheFirstEmptyLineWithoutCivsOfNewerEditions() {
        assertEquals(listOf(listOf(Named("Britons", 1, 30))), namedLog(loaded(anyOrder)))
    }

    @Test
    fun t052_presetsRepeatedAndUnknownDrawsArePassedOver() {
        val expected = listOf(listOf(Named("Celts", 1, CIVS.size), Named("Franks", 2, CIVS.size)))
        assertEquals(expected, namedLog(loaded(unknownParts)))
    }
}
