package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.meydan.ui.metro.LocalMetroMetrics

/**
 * One text primitive. Every label in the app goes through here so the sizes
 * stay on the 120/60/40/30/20/15 ramp and the weight stays Light or Regular.
 */
@Composable
fun MetroLabel(
    text: String,
    sizeSp: Float,
    color: Color,
    modifier: Modifier = Modifier,
    light: Boolean = false,
    trackingEm: Float = 0f,
    maxLines: Int = 1,
    align: TextAlign = TextAlign.Start,
) {
    val m = LocalMetroMetrics.current
    BasicText(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            color = color,
            fontSize = m.sp(sizeSp),
            fontFamily = FontFamily.SansSerif,
            fontWeight = if (light) FontWeight.Light else FontWeight.Normal,
            letterSpacing = m.sp(trackingEm * sizeSp),
            textAlign = align,
        ),
    )
}
