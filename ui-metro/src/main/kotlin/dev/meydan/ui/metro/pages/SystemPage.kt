package dev.meydan.ui.metro.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.widgets.MetroTile

/** The system page: eight tiles, two columns, in the spec order. */
@Composable
fun SystemPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val labels = listOf(
        stringResource(R.string.tile_settings),
        stringResource(R.string.tile_graphics),
        stringResource(R.string.tile_controls),
        stringResource(R.string.tile_audio),
        stringResource(R.string.tile_gpu_driver),
        stringResource(R.string.tile_system_files),
        stringResource(R.string.tile_theme),
        stringResource(R.string.tile_home),
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(m.headerGap))
        Column(
            modifier = Modifier.padding(horizontal = m.contentMargin),
            verticalArrangement = Arrangement.spacedBy(m.tileGap),
        ) {
            labels.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(m.tileGap)) {
                    pair.forEach { label ->
                        MetroTile(label = label, onClick = {})
                    }
                }
            }
        }
    }
}
