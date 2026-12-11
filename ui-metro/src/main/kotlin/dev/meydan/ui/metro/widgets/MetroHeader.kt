package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/**
 * Header zone: the caps app name on line 1, the big lowercase title on line 2.
 * The title is Light, 60 sp, never centred and never shrunk.
 */
@Composable
fun MetroHeaderZone(
    appName: String,
    title: String,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = m.contentMargin,
                end = m.contentMargin,
                top = statusBar + m.headerTop,
            ),
    ) {
        MetroLabel(
            text = appName.uppercase(),
            sizeSp = MetroTokens.appNameSize,
            color = c.text.copy(alpha = MetroTokens.appNameAlphaRest),
            trackingEm = 0.1f,
        )
        Spacer(Modifier.height(m.appNameGap))
        MetroLabel(
            text = title,
            sizeSp = MetroTokens.titleSize,
            color = c.text,
            light = true,
        )
    }
}
