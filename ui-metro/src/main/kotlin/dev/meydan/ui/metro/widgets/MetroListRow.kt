package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/**
 * One list row: leading image or icon, primary, optional secondary, optional
 * right value, optional chevron. No divider. A press dims the row.
 */
@Composable
fun MetroListRow(
    primary: String,
    modifier: Modifier = Modifier,
    secondary: String? = null,
    rightValue: String? = null,
    leading: @Composable (() -> Unit)? = null,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(m.listRow)
            .pointerInput(onClick, onLongClick) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick?.invoke() },
                    onLongPress = { onLongClick?.invoke() },
                )
            }
            .background(if (pressed) c.text.copy(alpha = MetroTokens.pressDim) else Color.Transparent)
            .padding(horizontal = m.listSidePad),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(m.listRow),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(Modifier.size(m.listImage), contentAlignment = Alignment.Center) { leading() }
                Spacer(Modifier.width(m.listSidePad))
            }
            Column(modifier = Modifier.weight(1f)) {
                MetroLabel(
                    text = primary,
                    sizeSp = MetroTokens.listPrimarySize,
                    color = c.text,
                )
                if (secondary != null) {
                    MetroLabel(
                        text = secondary,
                        sizeSp = MetroTokens.listSecondarySize,
                        color = c.secondary,
                        maxLines = 2,
                    )
                }
            }
            if (rightValue != null) {
                MetroLabel(
                    text = rightValue,
                    sizeSp = MetroTokens.listSecondarySize,
                    color = c.secondary,
                )
            }
            if (showChevron) {
                Spacer(Modifier.width(m.sliderGap))
                Chevron(color = c.text)
            }
        }
    }
}

/** A 1.5 dp chevron, drawn, never an icon font. */
@Composable
fun Chevron(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    Canvas(modifier = modifier.size(m.crumbChevron)) {
        val stroke = m.appBarStroke.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.3f, size.height * 0.2f),
            end = Offset(size.width * 0.65f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Square,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.65f, size.height * 0.5f),
            end = Offset(size.width * 0.3f, size.height * 0.8f),
            strokeWidth = stroke,
            cap = StrokeCap.Square,
        )
    }
}
