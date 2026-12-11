package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/**
 * The native settings row: gray label on top, white value under it, the
 * control level with the value, and the description under that. No divider.
 */
@Composable
fun MetroSettingsRow(
    label: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    description: String? = null,
    control: @Composable (() -> Unit)? = null,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(vertical = m.rowGap / 2f),
    ) {
        MetroLabel(
            text = label.lowercase(),
            sizeSp = MetroTokens.rowLabelSize,
            color = c.secondary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (value != null) {
                MetroLabel(
                    text = value,
                    sizeSp = MetroTokens.rowValueSize,
                    color = c.text,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            control?.invoke()
            if (showChevron) {
                Spacer(Modifier.width(m.sliderGap))
                Chevron(color = c.text)
            }
        }
        if (description != null) {
            Spacer(Modifier.height(m.appBarLabelGap))
            MetroLabel(
                text = description,
                sizeSp = MetroTokens.rowDescriptionSize,
                color = c.text.copy(alpha = MetroTokens.rowDescriptionAlpha),
                maxLines = 4,
            )
        }
    }
}
