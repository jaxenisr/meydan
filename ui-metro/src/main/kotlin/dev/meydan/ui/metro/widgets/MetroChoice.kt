package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/** A 20 square check. The whole row is the tap target. */
@Composable
fun MetroCheck(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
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
        Canvas(modifier = Modifier.size(m.checkSize)) {
            val stroke = m.radioStroke.toPx()
            if (checked) {
                drawRect(color = accent, size = size)
                drawLine(
                    color = c.text,
                    start = Offset(size.width * 0.2f, size.height * 0.55f),
                    end = Offset(size.width * 0.42f, size.height * 0.78f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Square,
                )
                drawLine(
                    color = c.text,
                    start = Offset(size.width * 0.42f, size.height * 0.78f),
                    end = Offset(size.width * 0.82f, size.height * 0.25f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Square,
                )
            } else {
                drawRect(
                    color = c.text,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke),
                )
            }
        }
        Spacer(Modifier.width(m.sliderGap))
        MetroLabel(text = label, sizeSp = MetroTokens.fieldTextSize, color = c.text)
    }
}

/** A 20 circle radio. The accent dot shows the choice. */
@Composable
fun MetroRadio(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = m.tapTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(modifier = Modifier.size(m.radioSize)) {
            val stroke = m.radioStroke.toPx()
            drawCircle(
                color = c.text,
                radius = size.minDimension / 2f - stroke / 2f,
                style = Stroke(stroke),
            )
            if (selected) {
                drawCircle(color = accent, radius = size.minDimension * 0.28f)
            }
        }
        Spacer(Modifier.width(m.sliderGap))
        MetroLabel(text = label, sizeSp = MetroTokens.fieldTextSize, color = c.text)
    }
}
