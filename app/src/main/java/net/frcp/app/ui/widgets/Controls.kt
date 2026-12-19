package net.frcp.app.ui.widgets

import net.frcp.app.ui.nineSlice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.frcp.app.device.Assets
import net.frcp.app.ui.Grayscale
import net.frcp.app.ui.Ink
import net.frcp.app.ui.Label
import net.frcp.app.ui.LocalImages
import net.frcp.app.ui.bit
import net.frcp.app.ui.drawCell
import net.frcp.app.ui.drawPart
import kotlin.math.roundToInt

fun Modifier.image(image: ImageBitmap) = drawBehind { drawPart(image, 0, 0, image.width, image.height) }

fun Modifier.enabledLook(enabled: Boolean) = alpha(if (enabled) 1f else 0.55f)

private val Unplaced = Modifier.layout { measurable, constraints ->
    val p = measurable.measure(constraints)
    layout(p.width, p.height) {}
}

fun Modifier.placed(shown: Boolean) = if (shown) this else then(Unplaced)

fun pressShift(pressed: Boolean) = if (pressed) 1.dp else 0.dp

private class ButtonLook(val image: String, val text: Color)

private fun buttonLook(pressed: Boolean) =
    if (pressed) ButtonLook("button_pressed", Ink.ButtonPressed) else ButtonLook("button", Ink.ButtonText)

private fun woodImage(look: Boolean) = if (look) "button_pressed_9slice" else "button_9slice"

@Composable
fun ParchmentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: DpSize = DpSize(100.dp, 30.dp),
) {
    val images = LocalImages.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val look = buttonLook(pressed)
    Box(
        modifier
            .size(size)
            .image(images[Assets.ui(look.image)])
            .clickable(source, null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val shift = pressShift(pressed)
        Label(text, Modifier.offset(shift, -shift), size = 14.sp, color = look.text, oneLine = true)
    }
}

@Composable
fun WoodButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier,
    down: Boolean = false,
    enabled: Boolean = true,
    content: @Composable BoxScope.(pressed: Boolean) -> Unit,
) {
    val images = LocalImages.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val look = pressed || down
    Box(
        modifier
            .nineSlice(images.nineSlice(Assets.ui(woodImage(look)), 6), 6.dp)
            .clickable(source, null, enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { content(look) }
}

@Composable
fun ShareButton(description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val icon = LocalImages.current[Assets.ui("share_icon")]
    WoodButton(description, onClick, modifier.size(37.dp)) { ButtonIcon(icon, it, DpSize(28.dp, 28.dp)) }
}

@Composable
fun ArrowButton(side: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    val arrow = LocalImages.current[Assets.arrow(side)]
    WoodButton(description, onClick, Modifier.size(34.dp).enabledLook(enabled), enabled = enabled) {
        ButtonIcon(arrow, it, DpSize(8.dp, 20.dp))
    }
}

@Composable
private fun ButtonIcon(icon: ImageBitmap, pressed: Boolean, size: DpSize) {
    val shift = pressShift(pressed)
    Box(
        Modifier.size(size).drawBehind {
            translate(shift.toPx(), -shift.toPx()) { drawPart(icon, 0, 0, icon.width, icon.height) }
        },
    )
}

@Composable
fun CheckBox(checked: Boolean, pressed: Boolean, size: Dp = 16.dp) {
    val atlas = LocalImages.current[Assets.ui("checkbox")]
    Box(
        Modifier.size(size).drawBehind { drawCell(atlas, 2 * checked.bit() + pressed.bit(), 2) },
    )
}

@Composable
fun CheckRow(
    text: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: TextUnit = 13.sp,
    gap: Dp = 4.dp,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Row(
        modifier.toggleable(checked, source, null, enabled = enabled, role = Role.Checkbox) { onToggle() },
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBox(checked, pressed)
        Label(text, size = size, oneLine = true)
    }
}

@Composable
fun RadioRow(
    text: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val atlas = LocalImages.current[Assets.ui("radio_button")]
    Row(
        modifier
            .enabledLook(enabled)
            .selectable(selected, null, null, enabled, Role.RadioButton, onSelect),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(16.dp).drawBehind { drawCell(atlas, selected.bit(), 2) })
        Label(text, size = 14.sp, oneLine = true)
    }
}

@Composable
fun ToggleIcon(image: ImageBitmap, on: Boolean, size: Dp, cell: Int? = null, cols: Int = 1) {
    val cross = LocalImages.current[Assets.ui("off")]
    Box(
        Modifier.size(size).drawBehind {
            drawIcon(image, cell, cols, Grayscale.takeUnless { on })
            if (!on) drawCross(cross)
        },
    )
}

private fun DrawScope.drawIcon(image: ImageBitmap, cell: Int?, cols: Int, filter: ColorFilter?) {
    if (cell == null) drawPart(image, 0, 0, image.width, image.height, colorFilter = filter)
    else drawCell(image, cell, cols, colorFilter = filter)
}

fun DrawScope.drawCross(cross: ImageBitmap) {
    val side = (size.width * 0.9f).roundToInt()
    val at = ((size.width - side) / 2).roundToInt()
    drawPart(cross, 0, 0, cross.width, cross.height, IntOffset(at, at), IntSize(side, side))
}
