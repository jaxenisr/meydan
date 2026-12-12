package dev.meydan.ui.metro.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.widgets.BarGlyph
import dev.meydan.ui.metro.widgets.Glyph
import dev.meydan.ui.metro.widgets.MetroLabel
import dev.meydan.ui.metro.widgets.MetroSettingsRow
import dev.meydan.ui.metro.widgets.MetroSlider
import kotlin.math.roundToInt

/** The audio page: two slider groups, then the vibrate and output rows. */
@Composable
fun AudioPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    var volume by remember { mutableFloatStateOf(0.6f) }
    var media by remember { mutableFloatStateOf(0.4f) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        SliderGroup(
            label = stringResource(R.string.section_volume),
            value = volume,
            onValueChange = { volume = it },
        )
        Spacer(Modifier.height(m.sectionTopGap))
        SliderGroup(
            label = stringResource(R.string.audio_media),
            value = media,
            onValueChange = { media = it },
        )
        Spacer(Modifier.height(m.sectionTopGap))
        MetroSettingsRow(
            label = stringResource(R.string.audio_vibrate),
            showChevron = true,
            onClick = {},
        )
        MetroSettingsRow(
            label = stringResource(R.string.audio_select_output),
            showChevron = true,
            onClick = {},
        )
    }
}

@Composable
private fun SliderGroup(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Bottom) {
            MetroLabel(
                text = (value * 100).roundToInt().toString(),
                sizeSp = MetroTokens.sliderValueSize,
                color = c.text,
                light = true,
            )
            MetroLabel(
                text = stringResource(R.string.audio_max),
                sizeSp = MetroTokens.volumeMaxSize,
                color = c.text.copy(alpha = MetroTokens.rowDescriptionAlpha),
            )
            MetroLabel(
                text = label.lowercase(),
                sizeSp = MetroTokens.rowDescriptionSize,
                color = c.text,
                modifier = Modifier.padding(start = m.textBoxPadding),
            )
        }
        Spacer(Modifier.height(m.rowGap))
        MetroSlider(
            value = value,
            onFractionChange = onValueChange,
            icon = { BarGlyph(Glyph.Square) },
        )
    }
}
