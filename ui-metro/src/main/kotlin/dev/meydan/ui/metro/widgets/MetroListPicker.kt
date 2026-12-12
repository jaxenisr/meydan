package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState

/**
 * The full page picker of section 7: rows 72 tall, the label on the left and
 * the radio circle on the right. A tap picks the value. Back keeps the old one.
 */
@Composable
fun MetroListPickerPage(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        options.forEachIndexed { index, option ->
            PickerRow(
                label = option,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
private fun PickerRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(m.appRow)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = m.contentMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetroLabel(
            text = label,
            sizeSp = MetroTokens.listPrimarySize,
            color = c.text,
            modifier = Modifier.weight(1f),
        )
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
    }
}
