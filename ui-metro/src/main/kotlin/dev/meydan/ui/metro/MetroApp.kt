package dev.meydan.ui.metro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.meydan.ui.metro.pages.MetroTestPage

/**
 * The one entry point of the UI. It owns the scale factor and the theme.
 * The app module calls it and does nothing else.
 */
@Composable
fun MetroApp(theme: MetroThemeState = MetroThemeState()) {
    val colors = if (theme.dark) DarkColors else LightColors
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        val scale = maxWidth.value / MetroTokens.referenceWidthDp
        val metrics = remember(scale) { MetroMetrics(scale) }
        CompositionLocalProvider(
            LocalMetroMetrics provides metrics,
            LocalMetroColors provides colors,
            LocalMetroAccent provides theme.accent,
        ) {
            MetroShell()
        }
    }
}

/** The shell shows the widget catalogue until the first product page lands. */
@Composable
private fun MetroShell() {
    MetroTestPage()
}
