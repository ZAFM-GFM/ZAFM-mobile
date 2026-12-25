package com.example.ui.navigation

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext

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
 * Tracks vertical scroll delta to smoothly tuck/shrink the floating pill navigation bar
 * on scroll-down and restore it immediately on scroll-up.
 */
@Stable
class FloatingBarScrollState(
    private val hideThresholdPx: Float = 28f,
    private val showThresholdPx: Float = 16f
) {
    var isVisible by mutableStateOf(true)
        private set

    private var accumulatedDelta by mutableFloatStateOf(0f)

    fun show() {
        isVisible = true
        accumulatedDelta = 0f
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val dy = available.y
            if (dy < 0f) {
                // Scrolling down toward lower content -> accumulate hide delta
                if (accumulatedDelta > 0f) accumulatedDelta = 0f
                accumulatedDelta += dy
                if (accumulatedDelta <= -hideThresholdPx && isVisible) {
                    isVisible = false
                }
            } else if (dy > 0f) {
                // Scrolling back up -> restore bar quickly
                if (accumulatedDelta < 0f) accumulatedDelta = 0f
                accumulatedDelta += dy
                if (accumulatedDelta >= showThresholdPx && !isVisible) {
                    isVisible = true
                }
            }
            return Offset.Zero
        }
    }
}

@Composable
fun rememberFloatingBarScrollState(): FloatingBarScrollState = remember {
    FloatingBarScrollState()
}

fun HapticFeedback.lightTap() {
    performHapticFeedback(HapticFeedbackType.TextHandleMove)
}

fun HapticFeedback.shortcutPress() {
    performHapticFeedback(HapticFeedbackType.LongPress)
}
