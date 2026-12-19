package net.frcp.app.picker

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class SettingsTest {
    private val webDefaults = """{"v":1,"showName":true,"showIcon":true,"showCounter":true,"jingles":true,
        "legacyJingles":true,"uiSounds":true,"drawOnLoad":false,"newRoundOnVisit":false,"fresh":true,"freshN":1000,
        "showRemaining":true,"autoReset":false,"autoToggle":false,"poolTiles":true,"tilesARow":5,
        "compactCivs":false}"""

    @Test
    fun t065_newSettingsSaveAsTheWebVersionsDefaults() {
        assertEquals(Json.parseToJsonElement(webDefaults), Json.parseToJsonElement(Settings().toJson()))
    }

    @Test
    fun t066_settingsReadBackAsTheyWereSaved() {
        val changed = Settings(
            showName = false, showIcon = false, showCounter = false, jingles = false, legacyJingles = false,
            uiSounds = false, drawOnLoad = true, newRoundOnVisit = true, fresh = false, freshN = 7,
            showRemaining = false, autoReset = true, autoToggle = true, poolTiles = false, tilesARow = 7,
            compactCivs = true,
        )
        assertEquals(changed, Settings.parse(changed.toJson()))
    }

    @Test
    fun t067_settingOfTheWrongTypeKeepsItsDefault() {
        val wrong = """{"showName":"false","jingles":0,"uiSounds":null,"fresh":[],"freshN":"5","autoReset":{}}"""
        assertEquals(Settings(), Settings.parse(wrong))
    }

    @Test
    fun t068_freshnessReadsWithinOneAndTheMost() {
        val saved = listOf("7", "1", "0", "-3", "2.5", "1000", "5000")
        val read = saved.map { Settings.parse("""{"freshN":$it}""").freshN }
        assertEquals(listOf(7, 1, 1, 1, 1, 1000, 1000), read)
    }

    @Test
    fun t069_civTilesToARowReadWithinThreeAndEight() {
        val saved = listOf("6", "3", "8", "0", "2", "9", "4.5", "\"7\"")
        val read = saved.map { Settings.parse("""{"tilesARow":$it}""").tilesARow }
        assertEquals(listOf(6, 3, 8, 3, 3, 8, 5, 5), read)
    }

    @Test
    fun t070_whatIsNotSavedSettingsReadsAsTheDefaults() {
        val raws = listOf(null, "", "not json", "[]", "42", "null", "\"text\"")
        assertEquals(emptyList<String?>(), raws.filter { Settings.parse(it) != Settings() })
    }
}
