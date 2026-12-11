package dev.meydan.ui.metro.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R

/**
 * The bottom bar of a busy page. `progress` is 0..1, or null while the end is
 * not known. No spinner, no dialog, no percent.
 */
@Composable
fun MetroProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val accent = LocalMetroAccent.current
    val c = LocalMetroColors.current
    val transition = rememberInfiniteTransition(label = "progressDots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(MetroTokens.progressLoop, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "progressPhase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(m.progressBarH)
            .background(c.background),
    ) {
        val fill = (progress ?: 1f).coerceIn(0f, 1f)
        Box(
            Modifier
                .fillMaxWidth(fill)
                .height(m.progressBarH)
                .background(accent.copy(alpha = MetroTokens.progressDim)),
        )
        val dotsModifier = if (progress == null) {
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = m.progressPad)
        } else {
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(fill)
                .padding(end = m.progressPad)
        }
        Row(
            modifier = dotsModifier,
            horizontalArrangement = Arrangement.spacedBy(m.progressDotGap),
        ) {
            val lit = (phase * MetroTokens.progressDots).toInt() % MetroTokens.progressDots
            repeat(MetroTokens.progressDots) { index ->
                val alpha = if (progress == null && index == lit) 1f else if (progress == null) 0.4f else 1f
                Box(
                    Modifier
                        .size(m.progressDot)
                        .background(Color.White.copy(alpha = alpha), CircleShape),
                )
            }
        }
    }
}

/**
 * The five dots above the `loading…` word. The pack flows right, one pass per
 * `progressLoop`, and nothing else moves.
 */
@Composable
fun MetroProgressDots(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val accent = LocalMetroAccent.current
    val transition = rememberInfiniteTransition(label = "loadingDots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(MetroTokens.progressLoop, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "loadingPhase",
    )
    val count = MetroTokens.loadingDots
    val width = m.loadingDotGap * (count - 1) + m.loadingDot
    Canvas(modifier = modifier.size(width, m.loadingDot)) {
        val dot = m.loadingDot.toPx()
        val gap = m.loadingDotGap.toPx()
        val shift = phase * gap
        for (index in 0 until count) {
            val x = index * gap + shift
            if (x > size.width - dot) continue
            drawCircle(
                color = accent,
                radius = dot / 2f,
                center = Offset(x + dot / 2f, size.height / 2f),
            )
        }
    }
}

/** Black page, five dots and the word, nothing else. */
@Composable
fun MetroLoadingScreen(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MetroProgressDots()
            Spacer(Modifier.height(m.loadingDotRise))
            MetroLabel(
                text = stringResource(R.string.loading),
                sizeSp = MetroTokens.loadingTextSize,
                color = c.text,
                light = true,
            )
        }
    }
}
