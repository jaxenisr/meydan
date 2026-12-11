package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/** Uppercase section label at 60 % white, 24 above and 8 below. */
@Composable
fun MetroSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    MetroLabel(
        text = text.uppercase(),
        sizeSp = MetroTokens.sectionLabelSize,
        color = c.text.copy(alpha = MetroTokens.rowDescriptionAlpha),
        modifier = modifier.padding(
            start = m.contentMargin,
            end = m.contentMargin,
            top = m.sectionTopGap,
            bottom = m.sectionBottomGap,
        ),
        trackingEm = 0.1f,
    )
}
