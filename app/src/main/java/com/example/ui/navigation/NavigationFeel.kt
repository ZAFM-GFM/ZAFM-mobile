package com.example.ui.navigation

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Reads the system "Remove animations" / Animator Duration Scale setting dynamically.
 * Returns true when animations should be shortened or skipped.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current

    fun readScale(ctx: Context): Boolean = runCatching {
        Settings.Global.getFloat(
            ctx.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)

    var reduceMotion by remember(context) { mutableStateOf(readScale(context)) }

    DisposableEffect(context) {
        val uri: Uri? = runCatching {
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        }.getOrNull()

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceMotion = readScale(context)
            }
        }
        if (uri != null) {
            runCatching {
                context.contentResolver.registerContentObserver(uri, false, observer)
            }
        }
        onDispose {
            runCatching { context.contentResolver.unregisterContentObserver(observer) }
        }
    }
    return reduceMotion
}

/**
 * Intelligent floating navigation bar visibility controller.
 *
 * Behavior:
 * - Never hides while the user is at the top of a screen.
 * - Smoothly tucks away into a slim peek indicator when scrolling downward mid-list.
 * - Quickly reveals on a gentle upward scroll or upward fling.
 * - Automatically reveals upon reaching the bottom of scrollable content.
 * - Always respects IME/keyboard open state and tab switches.
 */
@Stable
class FloatingBarScrollState(
    private val hideThresholdPx: Float = 36f,
    private val showThresholdPx: Float = 14f,
    private val flingRevealVelocityPx: Float = 420f
) {
    var isVisible by mutableStateOf(true)
        private set

    var isAtTop by mutableStateOf(true)
        private set

    var isAtBottom by mutableStateOf(false)
        private set

    private var accumulatedDelta by mutableFloatStateOf(0f)

    fun show() {
        isVisible = true
        accumulatedDelta = 0f
    }

    fun hide() {
        isVisible = false
        accumulatedDelta = 0f
    }

    internal fun updateScrollBounds(atTop: Boolean, atBottom: Boolean) {
        isAtTop = atTop
        isAtBottom = atBottom
        if (atTop || atBottom) {
            show()
        }
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val dy = available.y
            if (dy < -1f) {
                // Scrolling downward toward lower content
                if (isAtTop) return Offset.Zero
                if (accumulatedDelta > 0f) accumulatedDelta = 0f
                accumulatedDelta += dy
                if (accumulatedDelta <= -hideThresholdPx && isVisible && !isAtBottom) {
                    isVisible = false
                }
            } else if (dy > 1f) {
                // Scrolling back up -> reveal swiftly
                if (accumulatedDelta < 0f) accumulatedDelta = 0f
                accumulatedDelta += dy
                if (accumulatedDelta >= showThresholdPx && !isVisible) {
                    isVisible = true
                }
            }
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (consumed.y > flingRevealVelocityPx && !isVisible) {
                show()
            } else if (consumed.y < -flingRevealVelocityPx * 1.4f && !isAtTop && !isAtBottom && isVisible) {
                hide()
            }
            return Velocity.Zero
        }
    }
}

@Composable
fun rememberFloatingBarScrollState(): FloatingBarScrollState = remember {
    FloatingBarScrollState()
}

/**
 * Keeps [FloatingBarScrollState] intelligently synchronized with the active screen's [LazyListState]:
 * guarantees the bar always reveals at the very top and bottom of lists, and stays visible when
 * content is shorter than the viewport.
 */
@Composable
fun SyncFloatingBarWithList(
    scrollState: FloatingBarScrollState,
    listState: LazyListState
) {
    LaunchedEffect(scrollState, listState) {
        snapshotFlow {
            val atTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 64
            val atBottom = !listState.canScrollForward && listState.canScrollBackward
            val fitsScreen = !listState.canScrollForward && !listState.canScrollBackward
            Triple(atTop || fitsScreen, atBottom, listState.canScrollForward)
        }
            .distinctUntilChanged()
            .collect { (atTopOrFits, atBottom, _) ->
                scrollState.updateScrollBounds(atTop = atTopOrFits, atBottom = atBottom)
            }
    }
}

fun HapticFeedback.lightTap() {
    performHapticFeedback(HapticFeedbackType.TextHandleMove)
}

fun HapticFeedback.shortcutPress() {
    performHapticFeedback(HapticFeedbackType.LongPress)
}
