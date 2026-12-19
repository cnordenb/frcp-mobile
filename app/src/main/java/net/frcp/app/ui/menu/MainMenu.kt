package net.frcp.app.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.frcp.app.device.Assets
import net.frcp.app.picker.PickerViewModel
import net.frcp.app.ui.Ink
import net.frcp.app.ui.Label
import net.frcp.app.ui.LocalImages
import net.frcp.app.ui.drawPart
import net.frcp.app.ui.widgets.WoodButton
import net.frcp.app.ui.widgets.pressShift
import kotlin.math.roundToInt

@Composable
fun MainMenu(vm: PickerViewModel, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.End) {
        WoodButton("Menu", vm::toggleMenu, Modifier.size(44.dp, 40.dp), down = vm.menuOpen) { pressed ->
            MenuBars(pressed)
        }
        if (vm.menuOpen) MenuList(vm)
    }
}

@Composable
private fun BoxScope.MenuBars(pressed: Boolean) {
    val shift = pressShift(pressed)
    Box(
        Modifier.matchParentSize().drawBehind {
            for (y in listOf(11, 18, 25)) {
                drawRect(
                    Ink.Cream,
                    Offset((size.width - 24.dp.toPx()) / 2 + shift.toPx(), (y.dp - shift).toPx()),
                    Size(24.dp.toPx(), 3.dp.toPx()),
                )
            }
        },
    )
}

@Composable
private fun MenuList(vm: PickerViewModel) {
    fun item(action: () -> Unit): () -> Unit = {
        vm.closeMenu()
        action()
    }
    Spacer(Modifier.height(2.dp))
    Column(
        Modifier
            .widthIn(min = 190.dp)
            .width(IntrinsicSize.Max)
            .shadow(4.dp, RectangleShape)
            .background(Ink.Menu)
            .border(1.dp, Ink.Brown)
            .padding(2.dp),
    ) {
        MenuItem("Open Link ...", onClick = item(vm::openLinkDialog))
        MenuItem("Save Preset ...", onClick = item(vm::savePreset))
        MenuItem("Load Preset ...", onClick = item(vm::loadPreset))
        MenuItem("Tech Tree ...", external = true, onClick = item(vm::openTechTree))
        MenuItem("Options ...", onClick = item { vm.openOptions() })
        MenuItem("GitHub ...", external = true) { vm.openExternal(PickerViewModel.GITHUB) }
        MenuItem("Donate ...", external = true) { vm.openExternal(PickerViewModel.DONATE) }
        MenuItem("About ...", onClick = item(vm::openAbout))
    }
}

private class MenuLook(val background: Color, val icon: ColorFilter?, val text: Color)

private val MENU_PRESSED = MenuLook(Ink.Gold, ColorFilter.tint(Color.Black, BlendMode.SrcIn), Ink.Text)

private val MENU_UP = MenuLook(Color.Transparent, null, Ink.Cream)

private fun menuLook(pressed: Boolean) = if (pressed) MENU_PRESSED else MENU_UP

@Composable
private fun MenuItem(text: String, external: Boolean = false, onClick: () -> Unit) {
    val icon = LocalImages.current[Assets.ui("external")]
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val look = menuLook(pressed)
    Box(
        Modifier
            .fillMaxWidth()
            .background(look.background)
            .clickable(source, null, role = Role.Button, onClick = onClick)
            .drawBehind { if (external) drawExternal(icon, look.icon) }
            .padding(start = 32.dp, end = 18.dp, top = 10.dp, bottom = 10.dp),
    ) { Label(text, size = 15.sp, color = look.text, oneLine = true) }
}

private fun DrawScope.drawExternal(icon: ImageBitmap, filter: ColorFilter?) {
    val side = 12.dp.toPx().roundToInt()
    val at = IntOffset(9.dp.toPx().roundToInt(), ((size.height - side) / 2).roundToInt())
    drawPart(icon, 0, 0, icon.width, icon.height, at, IntSize(side, side), colorFilter = filter)
}
