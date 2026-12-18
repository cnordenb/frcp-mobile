package net.frcp.app.ui.tabs

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import net.frcp.app.picker.PickerViewModel
import net.frcp.app.picker.SwipeKind
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val SWIPE_MIN = 40.dp
private val SWIPE_SLOP = 10.dp
private const val TRAIL_MILLIS = 100

private val SwipeKind.edge
    get() = when (this) {
        SwipeKind.Draw, SwipeKind.Undo -> -1f to 0f
        SwipeKind.Reset -> 0f to -1f
        SwipeKind.Reroll -> 0f to 1f
    }

internal fun swipeKind(horizontal: Boolean, d: Float) = when {
    horizontal -> if (d < 0) SwipeKind.Draw else SwipeKind.Undo
    else -> if (d < 0) SwipeKind.Reroll else SwipeKind.Reset
}

internal fun swipeAxis(dx: Float, dy: Float, slop: Float): Boolean? =
    if (max(abs(dx), abs(dy)) < slop) null else abs(dx) > abs(dy)

internal data class IconPlace(val distance: Float, val alpha: Float)

internal fun swipePlaces(kind: SwipeKind, t: Float, travel: Float, acted: Boolean): Pair<IconPlace, IconPlace?> {
    val p = t / travel
    if (kind == SwipeKind.Draw) {
        val leaving = IconPlace(t, 1 - p)
        return if (acted) IconPlace(0f, 1f) to leaving else leaving to null
    }
    val fading = IconPlace(0f, 1 - p)
    val coming = IconPlace(travel - t, p)
    return if (acted) coming to fading else fading to coming
}

internal fun glideMillis(distance: Float, speed: Float) = (2 * distance / max(speed, 0.1f)).coerceIn(80f, 350f)

internal class SwipeLook {
    var iconX by mutableFloatStateOf(0f)
    var iconY by mutableFloatStateOf(0f)
    var iconAlpha by mutableFloatStateOf(1f)
    var ghostX by mutableFloatStateOf(0f)
    var ghostY by mutableFloatStateOf(0f)
    var ghostAlpha by mutableFloatStateOf(1f)
    var ghostShown by mutableStateOf(false)
    var ghostCell by mutableIntStateOf(0)
    var glide: Job? = null

    fun place(icon: Boolean, edge: Pair<Float, Float>, distance: Float, alpha: Float) {
        if (icon) {
            iconX = edge.first * distance
            iconY = edge.second * distance
            iconAlpha = alpha
        } else {
            ghostX = edge.first * distance
            ghostY = edge.second * distance
            ghostAlpha = alpha
        }
    }

    fun rest() {
        glide?.cancel()
        glide = null
        place(true, 0f to 0f, 0f, 1f)
        place(false, 0f to 0f, 0f, 1f)
        ghostShown = false
    }

    fun placeGhost(edge: Pair<Float, Float>, ghost: IconPlace?) {
        if (ghost != null) place(false, edge, ghost.distance, ghost.alpha)
        ghostShown = ghost != null
    }
}

private class Swipe(val x: Float, val y: Float) {
    var horizontal: Boolean? = null
    var kind: SwipeKind? = null
    var moves = false
    var travel = 1f
    var t = 0f
    var d = 0f
    var acted = false
    val trail = ArrayDeque<Pair<Long, Float>>()

    fun offset(at: Offset) = if (horizontal == true) at.x - x else at.y - y

    fun movingKind() = kind.takeIf { moves }

    fun canGlide() = moves && trail.isNotEmpty()

    fun mark(time: Long) {
        trail.addLast(time to d)
        repeat(trail.dropLast(2).count { time - it.first > TRAIL_MILLIS }) { trail.removeFirst() }
    }

    fun speed(): Float {
        val (t0, d0) = trail.first()
        val (t1, d1) = trail.last()
        return if (t1 > t0) abs(d1 - d0) / (t1 - t0) else 0f
    }

    fun settleAxis(at: Offset, slop: Float) {
        if (horizontal == null) horizontal = swipeAxis(at.x - x, at.y - y, slop)
    }
}

internal class SwipeTracker(
    private val vm: PickerViewModel,
    private val look: SwipeLook,
    private val scope: CoroutineScope,
    private val swipeAllowed: () -> Boolean,
) {
    var panel = Rect.Zero
    var icon = Rect.Zero

    private fun travel(kind: SwipeKind) = max(
        1f,
        when (kind) {
            SwipeKind.Reset -> icon.top - panel.top
            SwipeKind.Reroll -> panel.bottom - icon.bottom
            else -> icon.left - panel.left
        },
    )

    private fun paint(s: Swipe) {
        val kind = s.movingKind() ?: return
        val (icon, ghost) = swipePlaces(kind, s.t, s.travel, s.acted)
        look.place(true, kind.edge, icon.distance, icon.alpha)
        look.placeGhost(kind.edge, ghost)
    }

    private fun aim(s: Swipe, kind: SwipeKind) {
        if (kind != s.kind) reaim(s, kind)
    }

    private fun reaim(s: Swipe, kind: SwipeKind) {
        look.rest()
        val cell = vm.swipeCell(kind).takeIf { vm.settings.showIcon }
        s.kind = kind
        s.moves = cell != null
        s.travel = travel(kind)
        if (cell != null) look.ghostCell = cell
    }

    private fun follow(s: Swipe, change: PointerInputChange) {
        s.d = s.offset(change.position)
        s.mark(change.uptimeMillis)
        aim(s, swipeKind(s.horizontal == true, s.d))
        s.t = min(abs(s.d), s.travel)
        paint(s)
    }

    private fun glideTo(s: Swipe, to: Float) {
        if (s.canGlide()) glide(s, to)
    }

    private fun glide(s: Swipe, to: Float) {
        val from = s.t
        val ms = glideMillis(abs(to - from), s.speed())
        look.glide = scope.launch {
            val start = withFrameMillis { it }
            do {
                val k = ((withFrameMillis { it } - start) / ms).coerceIn(0f, 1f)
                s.t = from + (to - from) * (1 - (1 - k) * (1 - k))
                paint(s)
            } while (k < 1f)
            look.glide = null
            look.rest()
        }
    }

    private fun lift(s: Swipe, change: PointerInputChange, minimum: Float) {
        if (s.horizontal == null) return
        change.consume()
        follow(s, change)
        settle(s, minimum)
    }

    private fun settle(s: Swipe, minimum: Float) {
        if (abs(s.d) < minimum) glideTo(s, 0f) else act(s)
    }

    private fun act(s: Swipe) {
        s.kind?.let { act(s, it) }
    }

    private fun act(s: Swipe, kind: SwipeKind) {
        val before = vm.currentCell()
        vm.swipe(kind)
        if (s.moves) glideAway(s, before)
    }

    private fun glideAway(s: Swipe, before: Int) {
        s.acted = true
        look.ghostCell = before
        glideTo(s, s.travel)
    }

    private fun drag(s: Swipe, change: PointerInputChange, slop: Float) {
        s.settleAxis(change.position, slop)
        if (s.horizontal == null) return
        change.consume()
        follow(s, change)
    }

    private fun step(s: Swipe, change: PointerInputChange, slop: Float, minimum: Float): Boolean {
        if (change.pressed) drag(s, change, slop) else lift(s, change, minimum)
        return change.pressed
    }

    private fun stepIf(s: Swipe, change: PointerInputChange?, slop: Float, minimum: Float): Boolean {
        if (change == null) return false
        return step(s, change, slop, minimum)
    }

    private fun cancelled(s: Swipe) {
        if (s.horizontal != null) glideTo(s, 0f)
    }

    private suspend fun AwaitPointerEventScope.steps(s: Swipe, id: PointerId, slop: Float, minimum: Float) {
        do {
            val more = stepIf(s, awaitPointerEvent().changes.firstOrNull { it.id == id }, slop, minimum)
        } while (more)
    }

    private suspend fun AwaitPointerEventScope.guarded(s: Swipe, id: PointerId, slop: Float, minimum: Float) {
        try {
            steps(s, id, slop, minimum)
        } catch (e: CancellationException) {
            cancelled(s)
            throw e
        }
    }

    private suspend fun AwaitPointerEventScope.gesture(slop: Float, minimum: Float) {
        val down = awaitFirstDown(requireUnconsumed = false)
        look.rest()
        if (swipeAllowed()) guarded(Swipe(down.position.x, down.position.y), down.id, slop, minimum)
    }

    suspend fun track(input: PointerInputScope) = with(input) {
        val slop = SWIPE_SLOP.toPx()
        val minimum = SWIPE_MIN.toPx()
        awaitEachGesture { gesture(slop, minimum) }
    }
}
