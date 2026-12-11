package dev.meydan.ui.metro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em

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

/** Step 1 of the build order: a black shell with the caps app name only. */
@Composable
private fun MetroShell() {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(modifier = Modifier.fillMaxSize()) {
        BasicText(
            text = stringResource(R.string.app_name).uppercase(),
            modifier = Modifier.padding(start = m.contentMargin, top = statusBar + m.headerTop),
            style = TextStyle(
                color = Color.White.copy(alpha = MetroTokens.appNameAlphaRest),
                fontSize = m.sp(MetroTokens.appNameSize),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.1.em,
            ),
        )
    }
}
