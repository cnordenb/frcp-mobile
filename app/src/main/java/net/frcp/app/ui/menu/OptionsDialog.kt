package net.frcp.app.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.frcp.app.picker.OptionsPage
import net.frcp.app.picker.PickerViewModel
import net.frcp.app.picker.Settings
import net.frcp.app.ui.Ink
import net.frcp.app.ui.Label
import net.frcp.app.ui.bit
import net.frcp.app.ui.widgets.ArrowButton
import net.frcp.app.ui.widgets.CheckRow
import net.frcp.app.ui.widgets.ParchmentSlider
import net.frcp.app.ui.widgets.RadioRow
import net.frcp.app.ui.widgets.placed

private val POOL_VIEWS = listOf("List", "Tiles")

private val JINGLE_TYPES = listOf("Definitive Edition", "Legacy")

private val CIV_PLACES = listOf("Keep places", "Compact")

@Composable
fun OptionsDialog(vm: PickerViewModel, page: OptionsPage) {
    ParchmentDialog("Options: ${page.name}", vm::closeDialog, { OptionsButtons(vm, page) }) {
        Box { OptionsPage.entries.forEach { OptionsPageSlot(vm, it, it == page) } }
    }
}

@Composable
private fun RowScope.OptionsButtons(vm: PickerViewModel, page: OptionsPage) {
    Row(Modifier.padding(start = 17.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ArrowButton("left", "Previous page", page.turned(-1) != null) { vm.turnOptionsPage(-1) }
        ArrowButton("right", "Next page", page.turned(1) != null) { vm.turnOptionsPage(1) }
    }
    Spacer(Modifier.weight(1f))
    DialogButton("OK", vm::closeDialog)
}

@Composable
private fun OptionsPageSlot(vm: PickerViewModel, page: OptionsPage, shown: Boolean) {
    Column(Modifier.placed(shown), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (page == OptionsPage.General) GeneralPage(vm) else InterfacePage(vm)
    }
}

@Composable
private fun InterfacePage(vm: PickerViewModel) {
    val s = vm.settings
    Fieldset("Display") {
        Option(vm, "Show civ name", s.showName) { copy(showName = !showName) }
        Option(vm, "Show civ icon", s.showIcon) { copy(showIcon = !showIcon) }
        Option(vm, "Show round counter", s.showCounter) { copy(showCounter = !showCounter) }
        RadioOption("Pool tab view", POOL_VIEWS, s.poolTiles.bit()) {
            vm.toggleSetting { copy(poolTiles = it == 1) }
        }
        Label("Civ tiles per row: ${s.tilesARow}", size = 14.sp)
        ParchmentSlider(s.tilesARow, Settings.TILES_FEWEST, Settings.TILES_MOST, s.poolTiles, vm::setTilesARow, {})
        RadioOption("Civs of older editions", CIV_PLACES, s.compactCivs.bit()) {
            vm.toggleSetting { copy(compactCivs = it == 1) }
        }
    }
    Fieldset("When the app opens") {
        Option(vm, "Draw a civ", s.drawOnLoad) { copy(drawOnLoad = !drawOnLoad) }
        Option(vm, "Start a new round", s.newRoundOnVisit) { copy(newRoundOnVisit = !newRoundOnVisit) }
        Label("Civ pool and draw log are always kept.", color = Ink.Brown)
    }
}

@Composable
private fun GeneralPage(vm: PickerViewModel) {
    val s = vm.settings
    Fieldset("Sound") {
        OptionRow("Enable civ jingles", s.jingles) { vm.setJingles(!s.jingles) }
        RadioOption("Jingle type", JINGLE_TYPES, s.legacyJingles.bit(), s.jingles) {
            vm.setLegacyJingles(it == 1)
        }
        OptionRow("Enable UI sounds", s.uiSounds) { vm.setUiSounds(!s.uiSounds) }
    }
    Fieldset("Continuous freshness") { FreshnessOptions(vm) }
}

@Composable
private fun RadioOption(
    text: String,
    choices: List<String>,
    chosen: Int,
    enabled: Boolean = true,
    onChoose: (Int) -> Unit,
) {
    Label(text, size = 14.sp)
    Row(
        Modifier.heightIn(min = 36.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        choices.forEachIndexed { i, choice ->
            val choose = { if (i != chosen) onChoose(i) }
            RadioRow(choice, i == chosen, choose, Modifier.heightIn(min = 36.dp), enabled)
        }
    }
}

@Composable
private fun FreshnessOptions(vm: PickerViewModel) {
    val s = vm.settings
    val n = vm.view.pool.size
    Option(vm, "Enable continuous freshness", s.fresh) { copy(fresh = !fresh) }
    val max = vm.logic.freshMax(n)
    val value = vm.logic.freshLimit(n, s.freshN)
    Label(freshText(n, value, max), size = 14.sp)
    ParchmentSlider(value, 1, max, s.fresh && n >= 2, { vm.setFreshN(it, max) }, vm::freshNSettled)
    Label("When a round ends, these civs sit out the first draws of the next round.", color = Ink.Brown)
}

private fun freshText(n: Int, value: Int, max: Int) =
    if (n < 2) "Needs at least 2 civs in the pool"
    else "Exclude the last $value ${civWord(value)}${mostNote(value, max)}"

private fun civWord(count: Int) = if (count == 1) "civ" else "civs"

private fun mostNote(value: Int, max: Int) = if (value == max) " (the most)" else ""

@Composable
private fun OptionRow(text: String, checked: Boolean, onToggle: () -> Unit) =
    CheckRow(text, checked, onToggle, Modifier.fillMaxWidth().heightIn(min = 36.dp), size = 14.sp, gap = 8.dp)

@Composable
private fun Option(vm: PickerViewModel, text: String, checked: Boolean, change: Settings.() -> Settings) {
    OptionRow(text, checked) { vm.toggleSetting(change) }
}

@Composable
private fun Fieldset(legend: String, content: @Composable ColumnScope.() -> Unit) {
    var legendBox by remember { mutableStateOf(Rect.Zero) }
    Box(
        Modifier.fillMaxWidth().drawBehind {
            val y = legendBox.center.y
            val w = 1.dp.toPx()
            val gap = 3.dp.toPx()
            val right = size.width - w / 2
            val bottom = size.height - w / 2
            val left = w / 2
            drawLine(Ink.Group, Offset(left, y), Offset(legendBox.left - gap, y), w)
            drawLine(Ink.Group, Offset(legendBox.right + gap, y), Offset(right, y), w)
            drawLine(Ink.Group, Offset(left, y), Offset(left, bottom), w)
            drawLine(Ink.Group, Offset(right, y), Offset(right, bottom), w)
            drawLine(Ink.Group, Offset(left, bottom), Offset(right, bottom), w)
        },
    ) {
        Column(Modifier.padding(start = 10.dp, end = 10.dp, top = 22.dp, bottom = 10.dp), content = content)
        val measured = Modifier.padding(start = 10.dp).onGloballyPositioned { legendBox = it.boundsInParent() }
        Label(legend, measured, size = 14.sp, bold = true)
    }
}
