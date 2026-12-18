package net.frcp.app.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import net.frcp.app.picker.Effect
import net.frcp.app.picker.PickerViewModel
import net.frcp.app.picker.Toast
import net.frcp.app.ui.menu.Dialogs
import net.frcp.app.ui.menu.MainMenu
import net.frcp.app.ui.tabs.DrawTab
import net.frcp.app.ui.tabs.LogTab
import net.frcp.app.ui.tabs.PoolTab

private class MenuPress {
    var closedMenu = false

    fun press(vm: PickerViewModel, outside: Boolean) {
        closedMenu = vm.menuOpen && outside
    }

    fun allowsSwipe(vm: PickerViewModel) = !closedMenu && !vm.menuOpen
}

private fun closeMenuIfPressed(vm: PickerViewModel, press: MenuPress) {
    if (press.closedMenu) vm.closeMenu()
}

private fun activityWindow(view: View) = (view.context as? Activity)?.window

@Composable
private fun NavBarIcons(underNavBar: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = activityWindow(view)
        if (window != null) WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = underNavBar
    }
}

@Composable
fun AppScreen(vm: PickerViewModel) {
    CompositionLocalProvider(LocalImages provides vm.images, LocalOverscrollFactory provides null) {
        val press = remember { MenuPress() }
        var menuBounds by remember { mutableStateOf(Rect.Zero) }
        val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val underNavBar = WindowInsets.tappableElement.getBottom(LocalDensity.current) == 0
        NavBarIcons(underNavBar)
        BackHandler(enabled = vm.menuOpen, onBack = vm::closeMenu)
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        press.press(vm, !menuBounds.contains(down.position))
                        closeMenuIfPressed(vm, press)
                    }
                },
        ) {
            val aboveNavBar = WindowInsets.tappableElement.only(WindowInsetsSides.Bottom)
            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(aboveNavBar)) {
                val page = Page(maxWidth, maxHeight)
                val top = max(page.top, statusBar)
                Box(Modifier.fillMaxSize().pageArt(vm.images, vm.tab))
                val withinBorder = Modifier.padding(start = page.left, end = page.right, bottom = page.bottom)
                Tabs(vm, top, Modifier.fillMaxSize().then(withinBorder)) { press.allowsSwipe(vm) }
                page.TabBar(vm)
                MainMenu(
                    vm,
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = top + 10.dp, end = page.right)
                        .onGloballyPositioned { menuBounds = it.boundsInRoot() },
                )
                ToastView(vm.toast, Modifier.align(Alignment.TopCenter).offset(y = page.tabTop - 12.dp))
            }
            Dialogs(vm)
        }
        Effects(vm)
    }
}

@Composable
private fun Tabs(vm: PickerViewModel, pageTop: Dp, modifier: Modifier, swipeAllowed: () -> Boolean) {
    var built by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        repeat(2) { withFrameNanos { } }
        built = true
    }
    val tabs = listOf<@Composable () -> Unit>(
        { DrawTab(vm, pageTop, swipeAllowed) },
        { LogTab(vm, pageTop) },
        { PoolTab(vm, pageTop) },
    )
    Box(modifier) {
        tabs.forEachIndexed { i, tab -> key(i) { TabSlot(i == vm.tab, built, tab) } }
    }
}

private fun made(shown: Boolean, built: Boolean) = shown || built

private fun Modifier.placed(shown: Boolean) = if (shown) this else then(Unplaced)

@Composable
private fun TabSlot(shown: Boolean, built: Boolean, tab: @Composable () -> Unit) {
    if (made(shown, built)) Box(Modifier.fillMaxSize().placed(shown)) { tab() }
}

private val Unplaced = Modifier.layout { measurable, constraints ->
    val p = measurable.measure(constraints)
    layout(p.width, p.height) {}
}

@Composable
private fun ToastView(toast: Toast?, modifier: Modifier) {
    val alpha by animateFloatAsState(toastAlpha(toastShown(toast)), tween(150), label = "toast")
    if (toast != null) ToastBox(toast, alpha, modifier)
}

@Composable
private fun toastShown(toast: Toast?): Boolean {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(toast) { if (toast != null) flash { shown = it } }
    return shown
}

private suspend fun flash(show: (Boolean) -> Unit) {
    show(true)
    delay(2200)
    show(false)
}

private fun toastAlpha(shown: Boolean) = if (shown) 1f else 0f

@Composable
private fun ToastBox(toast: Toast, alpha: Float, modifier: Modifier) {
    if (alpha == 0f) return
    Box(
        modifier
            .alpha(alpha)
            .shadow(4.dp, RoundedCornerShape(3.dp))
            .background(Ink.Toast, RoundedCornerShape(3.dp))
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) { Label(toast.text, color = Color.White, oneLine = true) }
}

@Composable
private fun Effects(vm: PickerViewModel) {
    val context = LocalContext.current
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain"), vm::writePreset)
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), vm::readPreset)
    LaunchedEffect(vm) {
        vm.effects.collect { e ->
            try {
                perform(e, context, save, open)
            } catch (_: ActivityNotFoundException) {
                vm.linkFailed()
            }
        }
    }
}

private fun perform(
    e: Effect,
    context: Context,
    save: ActivityResultLauncher<String>,
    open: ActivityResultLauncher<Array<String>>,
) = when (e) {
    is Effect.OpenUrl -> context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(e.url)))
    is Effect.Share -> share(context, e.text)
    is Effect.SavePreset -> save.launch(e.fileName)
    Effect.LoadPreset -> open.launch(arrayOf("text/plain"))
}

private fun share(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, null))
}
