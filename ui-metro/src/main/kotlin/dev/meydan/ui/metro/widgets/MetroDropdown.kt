package dev.meydan.ui.metro.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/** A square text box: 1 dp outline, label in small caps above, value inside. */
@Composable
fun MetroTextBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(modifier = modifier) {
        MetroLabel(
            text = label.uppercase(),
            sizeSp = MetroTokens.rowLabelSize,
            color = c.secondary,
            trackingEm = 0.1f,
        )
        Spacer(Modifier.height(m.rowGap))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(m.textBoxHeight)
                .border(m.textBoxBorder, c.text)
                .padding(horizontal = m.textBoxPadding),
            contentAlignment = Alignment.CenterStart,
        ) {
            MetroLabel(
                text = value,
                sizeSp = MetroTokens.fieldTextSize,
                color = c.text,
            )
        }
    }
}

/**
 * The native select: the field opens in place as a white panel that covers it
 * and drops over the page below. No scrim, no dialog.
 */
@Composable
fun MetroDropdown(
    label: String,
    selectedIndex: Int,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    var open by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(MetroTokens.dropdownIn, easing = LinearEasing),
        label = "dropdownProgress",
    )

    Column(modifier = modifier.zIndex(if (open) 1f else 0f)) {
        MetroLabel(
            text = label.uppercase(),
            sizeSp = MetroTokens.rowLabelSize,
            color = c.secondary,
            trackingEm = 0.1f,
        )
        Spacer(Modifier.height(m.rowGap))
        Box(modifier = Modifier.fillMaxWidth()) {
            val value = options.getOrNull(selectedIndex).orEmpty()
            if (!open) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(m.textBoxHeight)
                        .border(m.textBoxBorder, c.text)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { open = true }
                        .padding(horizontal = m.textBoxPadding),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    MetroLabel(text = value, sizeSp = MetroTokens.fieldTextSize, color = c.text)
                }
            } else {
                val panelHeight = m.textBoxHeight + m.dropdownRow * options.size * progress
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(panelHeight)
                        .clipToBounds()
                        .graphicsLayer { alpha = 0.2f + 0.8f * progress }
                        .background(c.dropdownFill),
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(m.textBoxHeight)
                                .padding(horizontal = m.textBoxPadding),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            MetroLabel(
                                text = value,
                                sizeSp = MetroTokens.fieldTextSize,
                                color = accent,
                            )
                        }
                        options.forEachIndexed { index, option ->
                            val selected = index == selectedIndex
                            val interaction = remember { MutableInteractionSource() }
                            val pressed by interaction.collectIsPressedAsState()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(m.dropdownRow)
                                    .background(
                                        when {
                                            selected -> accent
                                            pressed -> accent.copy(alpha = 0.3f)
                                            else -> c.dropdownFill
                                        },
                                    )
                                    .clickable(interactionSource = interaction, indication = null) {
                                        onSelect(index)
                                        open = false
                                    }
                                    .padding(horizontal = m.menuLeft),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                MetroLabel(
                                    text = option,
                                    sizeSp = MetroTokens.dropdownTextSize,
                                    color = if (selected) c.text else c.dropdownText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One dropdown row, shown in the widget catalogue without opening. */
@Composable
fun DropdownPreviewRow(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(m.dropdownRow)
            .background(if (selected) accent else c.dropdownFill)
            .padding(horizontal = m.menuLeft),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetroLabel(
            text = text,
            sizeSp = MetroTokens.dropdownTextSize,
            color = if (selected) c.text else c.dropdownText,
        )
    }
}
