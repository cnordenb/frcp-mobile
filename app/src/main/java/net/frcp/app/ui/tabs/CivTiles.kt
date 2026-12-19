package net.frcp.app.ui.tabs

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.frcp.app.device.Assets
import net.frcp.app.logic.Civ
import net.frcp.app.picker.PickerViewModel
import net.frcp.app.picker.Settings
import net.frcp.app.ui.Grayscale
import net.frcp.app.ui.Ink
import net.frcp.app.ui.LocalImages
import net.frcp.app.ui.drawPart
import net.frcp.app.ui.widgets.ToggleIcon
import kotlin.math.roundToInt

private val TILE_GAP = 6.dp

internal fun pinchedTilesARow(start: Int, zoom: Float): Int =
    (start / zoom).roundToInt().coerceIn(Settings.TILES_FEWEST, Settings.TILES_MOST)

@Composable
internal fun ColumnScope.CivTiles(vm: PickerViewModel) {
    val logic = vm.logic
    val state = vm.view.state
    val perRow = vm.settings.tilesARow
    val compact = vm.settings.compactCivs
    val civRows = remember(logic, state.edition, perRow, compact) { civGrid(logic, state.edition, perRow, compact) }
    val font = tileFont()
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .pinch({ vm.settings.tilesARow }, vm::setTilesARow)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TILE_GAP),
    ) {
        for (row in civRows) CivTileRow(vm, row, perRow, font)
    }
}

@Composable
private fun CivTileRow(vm: PickerViewModel, row: List<Civ?>, perRow: Int, font: FontFamily) {
    Row(horizontalArrangement = Arrangement.spacedBy(TILE_GAP)) {
        for (c in row) CivTileCell(vm, c, font, Modifier.weight(1f).aspectRatio(1f))
        repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun CivTileCell(vm: PickerViewModel, c: Civ?, font: FontFamily, modifier: Modifier) {
    if (c != null) CivTile(c, vm.view.state.isOn(c.id), font, { vm.toggleCiv(c.id) }, modifier) else Spacer(modifier)
}

private fun Modifier.pinch(tilesARow: () -> Int, onChange: (Int) -> Unit) = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val start = tilesARow()
        var zoom = 1f
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            zoom = pinchStep(event, zoom) { onChange(pinchedTilesARow(start, it)) }
        } while (event.changes.any { it.pressed })
    }
}

private fun pinchStep(event: PointerEvent, zoom: Float, onZoom: (Float) -> Unit): Float {
    if (event.changes.count { it.pressed } < 2) return zoom
    val next = zoom * event.calculateZoom()
    event.changes.forEach { it.consume() }
    onZoom(next)
    return next
}

@Composable
private fun CivTile(c: Civ, on: Boolean, font: FontFamily, onToggle: () -> Unit, modifier: Modifier) {
    val images = LocalImages.current
    val box = images[Assets.ui("civ_box")]
    val filter = if (on) null else Grayscale
    BoxWithConstraints(
        modifier
            .drawBehind { drawPart(box, 0, 0, box.width, box.height, colorFilter = filter) }
            .toggleable(on, null, null, role = Role.Checkbox) { onToggle() },
    ) {
        val side = maxWidth
        Box(Modifier.offset(side * 0.1382f, side * 0.0488f)) {
            ToggleIcon(images[Assets.civIcon(c.file)], on, side * 0.7154f)
        }
        Box(
            Modifier.offset(side * 0.0325f, side * 0.813f).size(side * 0.935f, side * 0.1707f),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(c.name, style = tileName(side, on, font), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun tileFont(): FontFamily {
    val assets = LocalContext.current.assets
    val bold = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight))
    return remember(assets) { FontFamily(Font(Assets.TILE_FONT, assets, FontWeight.Bold, variationSettings = bold)) }
}

@Composable
private fun tileName(side: Dp, on: Boolean, font: FontFamily): TextStyle = with(LocalDensity.current) {
    val shadow = (side * 0.016f).toPx()
    TextStyle(
        brush = Brush.verticalGradient(listOf(Color.White, if (on) Ink.TileName else Ink.TileNameOff)),
        fontFamily = font,
        fontWeight = FontWeight.Bold,
        fontSize = (side * 0.0976f).toSp(),
        textAlign = TextAlign.Center,
        shadow = Shadow(Ink.TileShadow, Offset(shadow, shadow)),
    )
}
