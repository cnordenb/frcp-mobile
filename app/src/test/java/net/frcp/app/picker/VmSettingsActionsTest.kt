package net.frcp.app.picker

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import net.frcp.app.device.UiSound
import net.frcp.app.logic.idOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class VmSettingsActionsTest {
    private fun nameToggled() = TestPicker().also { p -> p.vm.toggleSetting { copy(showName = !showName) } }

    private fun jinglesOnThenOff() = TestPicker().also { p ->
        p.vm.draw()
        p.vm.setJingles(false)
    }

    private fun legacySwitchedOff(civ: String) = TestPicker(onlyCiv(civ)).also { p ->
        p.vm.draw()
        p.vm.setLegacyJingles(false)
    }

    private fun owned(p: TestPicker) = ViewModelStore().also { owner ->
        ViewModelProvider(owner, viewModelFactory { initializer { p.vm } })[PickerViewModel::class.java]
    }

    @Test
    fun t071_checkboxSettingIsSaved() {
        assertFalse(nameToggled().savedSettings.showName)
    }

    @Test
    fun t072_checkboxSettingSoundsTheButton() {
        assertEquals(uiSound(UiSound.Button), nameToggled().lastSound)
    }

    @Test
    fun t073_freshnessSliderSavesItsValue() {
        val p = TestPicker()
        p.vm.setFreshN(5, 28)
        assertEquals(5, p.savedSettings.freshN)
    }

    @Test
    fun t074_freshnessSlidersRightEndMeansTheMost() {
        val p = TestPicker()
        p.vm.setFreshN(5, 28)
        p.vm.setFreshN(28, 28)
        assertEquals(Settings.FRESH_MOST, p.savedSettings.freshN)
    }

    @Test
    fun t075_pinchedCivTilesToARowAreSaved() {
        val p = TestPicker()
        p.vm.setTilesARow(6)
        assertEquals(6, p.savedSettings.tilesARow)
    }

    @Test
    fun t076_turningJinglesOnPlaysTheCurrentCivs() {
        val p = TestPicker(settings = Settings(jingles = false))
        p.vm.draw()
        p.vm.setJingles(true)
        assertEquals(jingleOf(p.current), p.lastSound)
    }

    @Test
    fun t077_turningJinglesOffPlaysTheMuteSound() {
        assertEquals(uiSound(UiSound.Mute), jinglesOnThenOff().lastSound)
    }

    @Test
    fun t078_turningUiSoundsOffPlaysTheMuteSound() {
        val p = TestPicker()
        p.vm.setUiSounds(false)
        assertEquals(uiSound(UiSound.Mute), p.lastSound)
    }

    @Test
    fun t079_withUiSoundsOffTheButtonsAreSilent() {
        val p = TestPicker()
        p.vm.setUiSounds(false)
        val played = p.sounds.played.size
        p.vm.toggleCiv(idOf("Celts"))
        p.vm.selectTab(2)
        p.vm.undo()
        assertEquals(played, p.sounds.played.size)
    }

    @Test
    fun t080_switchingLegacyJinglesPlaysTheJingleInTheNewStyle() {
        assertEquals(jingleOf(idOf("Britons"), false), legacySwitchedOff("Britons").lastSound)
    }

    @Test
    fun t081_switchingLegacyJinglesSoundsTheViewForACivWithoutALegacyOne() {
        assertEquals(uiSound(UiSound.View), legacySwitchedOff("Wu").lastSound)
    }

    @Test
    fun t082_everyUiSoundLoadsAhead() {
        val p = TestPicker()
        assertEquals(emptyList<UiSound>(), UiSound.entries.filter { uiSound(it) !in p.sounds.loaded })
    }

    @Test
    fun t083_soundsAreLetGoWithTheViewModel() {
        val p = TestPicker()
        owned(p).clear()
        assertTrue(p.sounds.released)
    }

    @Test
    fun t084_optionsHaveTheGeneralAndInterfacePages() {
        assertEquals(listOf("General", "Interface"), OptionsPage.entries.map { it.name })
    }

    @Test
    fun t085_optionsOpenOnTheGeneralPage() {
        val p = TestPicker()
        p.vm.openOptions()
        assertEquals(Dialog.Options(OptionsPage.General), p.vm.dialog)
    }

    @Test
    fun t086_nextPageOfTheOptionsAfterGeneralIsInterface() {
        val p = TestPicker()
        p.vm.openOptions()
        p.vm.turnOptionsPage(1)
        assertEquals(Dialog.Options(OptionsPage.Interface), p.vm.dialog)
    }

    @Test
    fun t087_previousPageOfTheOptionsBeforeInterfaceIsGeneral() {
        val p = TestPicker()
        p.vm.openOptions(OptionsPage.Interface)
        p.vm.turnOptionsPage(-1)
        assertEquals(Dialog.Options(OptionsPage.General), p.vm.dialog)
    }
}
