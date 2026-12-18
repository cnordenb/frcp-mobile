package net.frcp.app.ui.widgets

import net.frcp.app.ui.nineSlice
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.frcp.app.device.Assets
import net.frcp.app.ui.Ink
import net.frcp.app.ui.LocalImages
import net.frcp.app.ui.Tile
import net.frcp.app.ui.drawPart
import net.frcp.app.ui.textStyle
import kotlin.math.roundToInt

internal const val GROOVE_START = 32f / 340f
internal const val GROOVE_LENGTH = 276f / 340f

internal fun sliderKnobAt(value: Int, min: Int, max: Int): Float {
    val fill = if (max > min) (value - min).toFloat() / (max - min) else 0f
    return GROOVE_START + GROOVE_LENGTH * fill
}

internal fun sliderValueAt(x: Float, width: Float, min: Int, max: Int): Int {
    val p = ((x - width * GROOVE_START) / (width * GROOVE_LENGTH)).coerceIn(0f, 1f)
    return (min + p * (max - min)).roundToInt()
}

@Composable
fun ParchmentSlider(value: Int, min: Int, max: Int, enabled: Boolean, onChange: (Int) -> Unit, onSettled: () -> Unit) {
    val images = LocalImages.current
    val track = images[Assets.ui("slider")]
    val knob = images[Assets.ui("slider_knob")]
    val change by rememberUpdatedState(onChange)
    val settled by rememberUpdatedState(onSettled)
    val knobAt = sliderKnobAt(value, min, max)
    Box(
        Modifier
            .fillMaxWidth()
            .height(30.dp)
            .enabledLook(enabled)
            .semantics {
                val steps = (max - min - 1).coerceAtLeast(0)
                progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), min.toFloat()..max.toFloat(), steps)
            }
            .sliderInput(enabled, min..max, change, settled)
            .drawBehind {
                val w = size.width
                val h = w * 25f / 340f
                val at = IntOffset(0, ((size.height - h) / 2).roundToInt())
                val dst = IntSize(w.roundToInt(), h.roundToInt())
                drawPart(track, 0, 0, 340, 25, at, dst)
                val end = w * knobAt
                clipRect(right = end) { drawPart(track, 0, 25, 340, 25, at, dst) }
                val k = 24.dp.toPx()
                val knobPlace = IntOffset((end - k / 2).roundToInt(), ((size.height - k) / 2).roundToInt())
                drawPart(knob, 0, 0, knob.width, knob.height, knobPlace, IntSize(k.roundToInt(), k.roundToInt()))
            },
    )
}

private fun Modifier.sliderInput(enabled: Boolean, range: IntRange, change: (Int) -> Unit, settled: () -> Unit) =
    if (enabled) sliderSetter(range, change, settled).sliderDrag(range, change, settled) else this

private fun Modifier.sliderSetter(range: IntRange, change: (Int) -> Unit, settled: () -> Unit) = semantics {
    setProgress { v ->
        change(v.roundToInt().coerceIn(range))
        settled()
        true
    }
}

private fun Modifier.sliderDrag(range: IntRange, change: (Int) -> Unit, settled: () -> Unit) = pointerInput(range) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        change(sliderValueAt(down.position.x, size.width.toFloat(), range.first, range.last))
        drag(down.id) {
            it.consume()
            change(sliderValueAt(it.position.x, size.width.toFloat(), range.first, range.last))
        }
        settled()
    }
}

@Composable
fun ParchmentTextField(
    value: String,
    onValueChange: (String) -> Unit,
    onGo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slices = LocalImages.current.nineSlice(Assets.ui("textfield_9slice"), 15)
    BasicTextField(
        value, onValueChange,
        modifier
            .fillMaxWidth()
            .background(Ink.Field)
            .nineSlice(slices, 7.dp, Tile.Stretch)
            .padding(horizontal = 9.dp, vertical = 9.dp),
        singleLine = true,
        textStyle = textStyle(14.sp, color = Color.White),
        cursorBrush = SolidColor(Color.White),
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(onGo = { onGo() }),
    )
}
