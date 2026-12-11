package dev.meydan.ui.metro.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import androidx.compose.ui.unit.lerp

/** One circle in the app bar. */
class BarCircle(
    val label: String,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit,
)

/**
 * The bottom app bar. Closed it is 72 tall with a centred circle group and the
 * "..." at the right. Open it grows upward. Its bottom edge never moves, the
 * circles travel up with the strip, and the labels fade in with the growth.
 */
@Composable
fun MetroAppBar(
    circles: List<BarCircle>,
    menuItems: List<String>,
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onMenuClick: (Int) -> Unit = {},
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    var fullHeightPx by remember { mutableIntStateOf(0) }
    val progress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = tween(MetroTokens.overflowIn, easing = LinearEasing),
        label = "barProgress",
    )
    val fullHeight = with(density) { fullHeightPx.toDp() }
    val targetHeight = if (isOpen && fullHeight > m.appBarHeight) fullHeight else m.appBarHeight
    val height by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = tween(MetroTokens.overflowIn, easing = LinearEasing),
        label = "barHeight",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .background(c.appBarFill),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = configuration.screenHeightDp.dp * MetroTokens.appBarMenuMax)
                .wrapContentHeight(unbounded = true, align = Alignment.Top)
                .onSizeChanged { fullHeightPx = it.height },
        ) {
            Spacer(
                Modifier.height(
                    lerp(
                        (m.appBarHeight - m.appBarCircle) / 2f,
                        m.appBarPadTop,
                        progress,
                    ),
                ),
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.spacedBy(m.appBarGap),
                    verticalAlignment = Alignment.Top,
                ) {
                    circles.forEach { circle ->
                        CircleItem(circle = circle, labelAlpha = progress)
                    }
                }
                OverflowDots(
                    onClick = { onOpenChange(!isOpen) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            end = m.appBarSide,
                            top = (m.appBarCircle - m.appBarDots) / 2f,
                        ),
                )
            }
            Spacer(Modifier.height(m.sectionTopGap))
            menuItems.forEachIndexed { index, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(m.menuRow)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            onMenuClick(index)
                            onOpenChange(false)
                        }
                        .padding(start = m.menuLeft),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    MetroLabel(
                        text = item.lowercase(),
                        sizeSp = MetroTokens.menuLabelSize,
                        color = c.text,
                    )
                }
            }
            Spacer(Modifier.height(m.menuBottomInset))
        }
    }
}

@Composable
private fun CircleItem(circle: BarCircle, labelAlpha: Float) {
    val m = LocalMetroMetrics.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val ringColor = LocalMetroColors.current.text
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = m.appBarCircle)
            .semantics { contentDescription = circle.label },
    ) {
        Box(
            modifier = Modifier
                .size(m.appBarCircle)
                .border(m.appBarStroke, ringColor.copy(alpha = if (pressed) 0.5f else 1f), CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = circle.onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(m.appBarIcon)
                    .graphicsLayer { alpha = if (pressed) 0.5f else 1f },
            ) {
                circle.icon()
            }
        }
        Spacer(Modifier.height(m.appBarLabelGap))
        MetroLabel(
            text = circle.label.lowercase(),
            sizeSp = MetroTokens.appBarLabelSize,
            color = ringColor.copy(alpha = labelAlpha),
            maxLines = 2,
            align = TextAlign.Center,
        )
    }
}

@Composable
private fun OverflowDots(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val color = LocalMetroColors.current.text
    Row(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        ),
        horizontalArrangement = Arrangement.spacedBy(m.appBarDotsGap),
    ) {
        repeat(3) {
            Box(
                Modifier
                    .size(m.appBarDots)
                    .background(color, CircleShape),
            )
        }
    }
}

/** Glyphs are drawn, never loaded from an icon font. */
enum class Glyph { Plus, Refresh, Square }

/** A small drawn glyph for a circle. */
@Composable
fun BarGlyph(kind: Glyph, modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    val m = LocalMetroMetrics.current
    val color = if (tint == Color.Unspecified) LocalMetroColors.current.text else tint
    Canvas(modifier = modifier.size(m.appBarIcon)) {
        val stroke = m.appBarStroke.toPx()
        when (kind) {
            Glyph.Plus -> {
                drawLine(color, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), stroke)
                drawLine(color, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), stroke)
            }
            Glyph.Refresh -> drawArc(
                color = color,
                startAngle = 40f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(stroke, stroke),
                size = Size(size.width - stroke * 2, size.height - stroke * 2),
                style = Stroke(stroke),
            )
            Glyph.Square -> drawRect(
                color = color,
                topLeft = Offset(stroke, stroke),
                size = Size(size.width - stroke * 2, size.height - stroke * 2),
                style = Stroke(stroke),
            )
        }
    }
}
