package dev.meydan.ui.metro.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import kotlin.math.abs

/**
 * The native WP slider: flat thick track, white square thumb, accent only on
 * the filled part. The thumb follows the finger one to one. A tap on the track
 * moves it there in `sliderSnap`.
 */
@Composable
fun MetroSlider(
    value: Float,
    onFractionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current

    var thumbFraction by remember { mutableStateOf(value.coerceIn(0f, 1f)) }
    var tapTarget by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(value) {
        val next = value.coerceIn(0f, 1f)
        if (tapTarget == null && abs(next - thumbFraction) > 0.0005f) {
            thumbFraction = next
        }
    }

    LaunchedEffect(tapTarget) {
        val target = tapTarget ?: return@LaunchedEffect
        animate(
            initialValue = thumbFraction,
            targetValue = target,
            animationSpec = tween(MetroTokens.sliderSnap, easing = LinearEasing),
        ) { frame, _ ->
            thumbFraction = frame
            onFractionChange(frame)
        }
        tapTarget = null
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(m.sliderIcon), contentAlignment = Alignment.Center) {
            icon()
        }
        Spacer(Modifier.width(m.sliderGap))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(m.tapTarget)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val thumbWidth = m.sliderThumbW.toPx()
                        val usable = (size.width - thumbWidth).coerceAtLeast(1f)
                        var moved = false
                        drag(down.id) { change ->
                            moved = true
                            val next = ((change.position.x - thumbWidth / 2f) / usable).coerceIn(0f, 1f)
                            thumbFraction = next
                            onFractionChange(next)
                            change.consume()
                        }
                        if (!moved) {
                            tapTarget = ((down.position.x - thumbWidth / 2f) / usable).coerceIn(0f, 1f)
                        }
                    }
                },
        ) {
            val trackHeight = m.sliderTrack.toPx()
            val thumbWidth = m.sliderThumbW.toPx()
            val thumbHeight = m.sliderThumbH.toPx()
            val usable = (size.width - thumbWidth).coerceAtLeast(0f)
            val centerY = size.height / 2f
            val fractionNow = thumbFraction.coerceIn(0f, 1f)
            drawRect(
                color = c.sliderRest,
                topLeft = Offset(thumbWidth / 2f, centerY - trackHeight / 2f),
                size = Size(usable, trackHeight),
            )
            drawRect(
                color = accent,
                topLeft = Offset(thumbWidth / 2f, centerY - trackHeight / 2f),
                size = Size(usable * fractionNow, trackHeight),
            )
            drawRect(
                color = c.text,
                topLeft = Offset(
                    thumbWidth / 2f + usable * fractionNow - thumbWidth / 2f,
                    centerY - thumbHeight / 2f,
                ),
                size = Size(thumbWidth, thumbHeight),
            )
        }
    }
}
