package dev.meydan.ui.metro.shell

import android.animation.ValueAnimator
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroMetrics
import dev.meydan.ui.metro.MetroTokens
import kotlinx.coroutines.flow.collect
import kotlin.math.abs

/** The scroll state of the page that is now in front. */
val LocalMetroPageScroll = staticCompositionLocalOf<ScrollState?> { null }

/** How much room the big title takes at the top of the content zone. */
val LocalMetroPageHeaderInset = staticCompositionLocalOf { 0.dp }

/**
 * The page owns the scroll state. The shell gives the one shared state so it
 * can read the offset for the header collapse and the content transform.
 */
@Composable
fun rememberMetroPageScrollState(): ScrollState {
    val shared = LocalMetroPageScroll.current
    return shared ?: remember { ScrollState(0) }
}

/** The height of one big title, measured with the same style it is drawn in. */
@Composable
fun rememberMetroTitleHeight(title: String, enabled: Boolean = true): Dp {
    if (!enabled) return 0.dp
    val metrics = LocalMetroMetrics.current
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    return remember(title, metrics, density, measurer) {
        val result = measurer.measure(
            text = AnnotatedString(title),
            style = TextStyle(
                fontSize = metrics.sp(MetroTokens.titleSize),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Light,
            ),
            maxLines = 1,
            softWrap = false,
        )
        with(density) { result.size.height.toDp() }
    }
}

/**
 * The one scroll motion state of a page: header collapse (5b), the fast tilt,
 * the squeeze (5c) and the pull at the ends (5d). It reads the scroll offset
 * directly, so the numbers are one to one with the finger and need no timer.
 */
@Stable
class MetroScrollMotion internal constructor(
    val scroll: ScrollState,
    private val metrics: MetroMetrics,
    private val density: Float,
    private val collapsePx: Float,
    private val collapseEnabled: Boolean,
    private val motionEnabled: Boolean,
) {
    internal var speed by mutableFloatStateOf(0f)
    internal var pull by mutableFloatStateOf(0f)
    private var rawPull = 0f

    private val squeezeDistancePx: Float
        get() = metrics.dp(MetroTokens.squeezeDistance).value * density

    private val firstPullPx: Float
        get() = metrics.dp(MetroTokens.overscrollFirst).value * density

    private val maxPullPx: Float
        get() = metrics.dp(MetroTokens.overscrollMax).value * density

    val progress: Float
        get() = if (collapseEnabled) {
            (scroll.value / collapsePx).coerceIn(0f, 1f)
        } else {
            0f
        }

    private val fadeProgress: Float
        get() = (progress / MetroTokens.collapseFade).coerceIn(0f, 1f)

    val titleAlpha: Float
        get() = 1f - fadeProgress

    val appNameAlpha: Float
        get() = MetroTokens.appNameAlphaRest +
            (MetroTokens.appNameAlphaActive - MetroTokens.appNameAlphaRest) * fadeProgress

    private val squeezeProgress: Float
        get() = (scroll.value / squeezeDistancePx).coerceIn(0f, 1f)

    val scale: Float
        get() {
            if (!motionEnabled) return 1f
            val base = MetroTokens.squeezeAtTop -
                (MetroTokens.squeezeAtTop - MetroTokens.squeezeMax) * squeezeProgress
            return base - (MetroTokens.squeezeMax - MetroTokens.squeezeFastMax) * speed
        }

    val rotationX: Float
        get() = if (motionEnabled) MetroTokens.tiltMax * speed else 0f

    val translationY: Float
        get() {
            var value = pull
            value -= metrics.dp(MetroTokens.headerGap - MetroTokens.headerGapCollapsed).value *
                density * progress
            if (motionEnabled) {
                value += metrics.dp(MetroTokens.squeezeLift).value * density * squeezeProgress
                value += metrics.dp(MetroTokens.liftMax).value * density * speed
            }
            return value
        }

    /** The pull at the ends: the first 48 dp follow the finger, then half. */
    val connection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            Offset(0f, handlePreScroll(available.y))
    }

    internal fun handlePreScroll(availableY: Float): Float {
        if (scroll.maxValue == 0) return 0f
        if (pull != 0f) return addPull(availableY)
        if (availableY > 0f && !scroll.canScrollBackward) {
            return addPull(availableY)
        }
        if (availableY < 0f && !scroll.canScrollForward) {
            return addPull(availableY)
        }
        return 0f
    }

    private fun addPull(delta: Float): Float {
        if (rawPull == 0f && pull != 0f) rawPull = rawFromPull(pull)
        val limit = firstPullPx + (maxPullPx - firstPullPx * MetroTokens.overscrollFactor) /
            (MetroTokens.overscrollFactor / 2f)
        val proposed = rawPull + delta
        val next = when {
            rawPull > 0f && proposed < 0f -> 0f
            rawPull < 0f && proposed > 0f -> 0f
            else -> proposed.coerceIn(-limit, limit)
        }
        val consumed = next - rawPull
        rawPull = next
        pull = if (next == 0f) 0f else scalePull(next)
        return consumed
    }

    private fun rawFromPull(displayed: Float): Float {
        val distance = abs(displayed)
        val firstScaled = firstPullPx * MetroTokens.overscrollFactor
        val raw = if (distance <= firstScaled) {
            distance / MetroTokens.overscrollFactor
        } else {
            firstPullPx + (distance - firstScaled) / (MetroTokens.overscrollFactor / 2f)
        }
        return if (displayed < 0f) -raw else raw
    }

    private fun scalePull(raw: Float): Float {
        val sign = if (raw < 0f) -1f else 1f
        val distance = abs(raw)
        val factor = MetroTokens.overscrollFactor
        val scaled = if (distance <= firstPullPx) {
            distance * factor
        } else {
            firstPullPx * factor + (distance - firstPullPx) * factor / 2f
        }
        return sign * scaled.coerceAtMost(maxPullPx)
    }

    internal fun resetRawPull() {
        rawPull = 0f
    }

    internal fun resetPull() {
        rawPull = 0f
        pull = 0f
    }
}

/**
 * Builds the motion state and drives the return curves. The tilt and the
 * squeeze stay at 0 when the system turns animations off.
 */
@Composable
fun rememberMetroScrollMotion(
    scroll: ScrollState,
    titleHeight: Dp,
    collapseEnabled: Boolean,
): MetroScrollMotion {
    val metrics = LocalMetroMetrics.current
    val density = LocalDensity.current
    val animationsEnabled = remember { ValueAnimator.areAnimatorsEnabled() }
    val collapsePx = with(density) { titleHeight.toPx() }.coerceAtLeast(1f)
    val motion = remember(scroll, metrics, density, collapsePx, collapseEnabled, animationsEnabled) {
        MetroScrollMotion(
            scroll = scroll,
            metrics = metrics,
            density = density.density,
            collapsePx = collapsePx,
            collapseEnabled = collapseEnabled,
            motionEnabled = animationsEnabled,
        )
    }

    LaunchedEffect(motion, animationsEnabled) {
        if (!animationsEnabled) return@LaunchedEffect
        var lastValue = scroll.value
        var lastTime = 0L
        snapshotFlow { scroll.value }.collect { value ->
            val now = System.nanoTime()
            if (lastTime != 0L) {
                val seconds = (now - lastTime) / 1_000_000_000f
                if (seconds > 0f) {
                    val dpPerSecond = (value - lastValue) / seconds / density.density
                    motion.speed = ((abs(dpPerSecond) - MetroTokens.tiltStartSpeed) /
                        (MetroTokens.tiltFullSpeed - MetroTokens.tiltStartSpeed))
                        .coerceIn(0f, 1f)
                }
            }
            lastValue = value
            lastTime = now
        }
    }

    val scrolling = scroll.isScrollInProgress
    LaunchedEffect(motion, scrolling, animationsEnabled) {
        if (!scrolling && motion.speed > 0f) {
            animate(
                initialValue = motion.speed,
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = MetroTokens.tiltReturn,
                    easing = MetroTokens.decelerateCurve,
                ),
            ) { value, _ -> motion.speed = value }
        }
    }
    LaunchedEffect(motion, scrolling) {
        if (!scrolling && motion.pull != 0f) {
            motion.resetRawPull()
            animate(
                initialValue = motion.pull,
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = MetroTokens.overscrollReturn,
                    easing = MetroTokens.decelerateCurve,
                ),
            ) { value, _ -> motion.pull = value }
        }
    }

    return motion
}
