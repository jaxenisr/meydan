package dev.meydan.ui.metro

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalMetroMetrics = staticCompositionLocalOf<MetroMetrics> {
    error("MetroApp must provide LocalMetroMetrics")
}

val LocalMetroColors = staticCompositionLocalOf { DarkColors }

val LocalMetroAccent = staticCompositionLocalOf { MetroTokens.accentDefault }

/** The saved look of the app. One value at start, no reflection. */
@Immutable
data class MetroThemeState(
    val dark: Boolean = true,
    val accent: Color = MetroTokens.accentDefault,
)
