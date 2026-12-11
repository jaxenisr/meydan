package dev.meydan.ui.metro.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/**
 * The native Windows Phone switch: square, white outline, white square knob,
 * accent fill when on. It is used on its own and inside [MetroToggle].
 */
@Composable
fun MetroSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    val progress = remember { Animatable(if (checked) 1f else 0f) }

    LaunchedEffect(checked) {
        progress.animateTo(
            targetValue = if (checked) 1f else 0f,
            animationSpec = tween(MetroTokens.toggle, easing = LinearEasing),
        )
    }

    Canvas(
        modifier = modifier
            .size(m.toggleWidth, m.toggleHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
            ) { onCheckedChange(!checked) },
    ) {
        val border = m.toggleBorder.toPx()
        val knobWidth = m.toggleKnob.toPx()
        val innerHeight = size.height - border * 2f
        val travel = (size.width - border * 2f - knobWidth).coerceAtLeast(0f)
        val p = progress.value
        val knobX = border + travel * p
        drawRect(color = Color.Black, topLeft = Offset.Zero, size = size)
        val fillWidth = (knobX - border).coerceAtLeast(0f)
        if (fillWidth > 0f) {
            drawRect(color = accent, topLeft = Offset(border, border), size = Size(fillWidth, innerHeight))
        }
        drawRect(color = c.text, topLeft = Offset(knobX, border), size = Size(knobWidth, innerHeight))
        drawRect(
            color = c.text,
            topLeft = Offset(border / 2f, border / 2f),
            size = Size(size.width - border, size.height - border),
            style = Stroke(width = border),
        )
    }
}

/** Label, value word and the switch. The whole row is the tap target. */
@Composable
fun MetroToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    valueText: String,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) }
            .heightIn(min = m.tapTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            MetroLabel(
                text = label.lowercase(),
                sizeSp = MetroTokens.rowLabelSize,
                color = c.secondary,
            )
            MetroLabel(
                text = valueText.lowercase(),
                sizeSp = MetroTokens.rowValueSize,
                color = c.text,
            )
        }
        Spacer(Modifier.weight(1f))
        MetroSwitch(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(m.contentMargin))
    }
}
