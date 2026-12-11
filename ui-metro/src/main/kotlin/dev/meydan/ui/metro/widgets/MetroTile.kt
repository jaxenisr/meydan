package dev.meydan.ui.metro.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A Metro tile. The pressed point goes into the screen: the tile tilts around
 * the finger, dims and scales a little. No ripple, no vibration.
 */
@Composable
fun MetroTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
    accentFill: Boolean = false,
    icon: @Composable BoxScope.() -> Unit = {},
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current

    val press = remember { Animatable(0f) }
    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var pressPoint by remember { mutableStateOf<Offset?>(null) }

    val width = if (wide) m.tileSize * 2f + m.tileGap else m.tileSize

    LaunchedEffect(pressPoint) {
        val point = pressPoint
        if (point == null) {
            coroutineScope {
                launch { press.animateTo(0f, tween(MetroTokens.tileTiltReturn, easing = LinearEasing)) }
                launch { tiltX.animateTo(0f, tween(MetroTokens.tileTiltReturn, easing = LinearEasing)) }
                launch { tiltY.animateTo(0f, tween(MetroTokens.tileTiltReturn, easing = LinearEasing)) }
            }
        } else {
            val w = boxSize.width.toFloat()
            val h = boxSize.height.toFloat()
            if (w > 0f && h > 0f) {
                val dx = ((point.x - w / 2f) / (w / 2f)).coerceIn(-1f, 1f)
                val dy = ((point.y - h / 2f) / (h / 2f)).coerceIn(-1f, 1f)
                delay(MetroTokens.tileTiltStart.toLong())
                coroutineScope {
                    launch { press.animateTo(1f, tween(MetroTokens.tilePress, easing = LinearEasing)) }
                    launch {
                        tiltX.animateTo(
                            targetValue = dy * MetroTokens.tileTiltMax,
                            animationSpec = tween(MetroTokens.tilePress, easing = LinearEasing),
                        )
                    }
                    launch {
                        tiltY.animateTo(
                            targetValue = -dx * MetroTokens.tileTiltMax,
                            animationSpec = tween(MetroTokens.tilePress, easing = LinearEasing),
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .size(width = width, height = m.tileSize)
            .onSizeChanged { boxSize = it }
            .graphicsLayer {
                val p = press.value
                scaleX = 1f - (1f - MetroTokens.tileScalePressed) * p
                scaleY = 1f - (1f - MetroTokens.tileScalePressed) * p
                rotationX = tiltX.value
                rotationY = tiltY.value
                cameraDistance = m.dp(MetroTokens.cameraDistanceDp).toPx()
                alpha = 1f - (1f - MetroTokens.tileDimPressed) * p
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressPoint = down.position
                    val up = waitForUpOrCancellation()
                    pressPoint = null
                    if (up != null) onClick()
                }
            }
            .background(if (accentFill) accent else c.tileFill),
    ) {
        icon()
        MetroLabel(
            text = label,
            sizeSp = MetroTokens.tileLabelSize,
            color = MetroTokens.tileLabel,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(m.tileLabelInset),
        )
    }
}
