package dev.meydan.ui.metro.widgets

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens

/** The one line search field: 1 dp outline, accent cursor, no decoration. */
@Composable
fun MetroSearchBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(m.textBoxHeight)
            .border(m.textBoxBorder, c.text),
    ) {
        if (value.isEmpty()) {
            MetroLabel(
                text = placeholder,
                sizeSp = MetroTokens.fieldTextSize,
                color = c.secondary,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = m.textBoxPadding),
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = c.text,
                fontSize = m.sp(MetroTokens.fieldTextSize),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
            ),
            cursorBrush = SolidColor(accent),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .padding(horizontal = m.textBoxPadding),
        )
    }
}
