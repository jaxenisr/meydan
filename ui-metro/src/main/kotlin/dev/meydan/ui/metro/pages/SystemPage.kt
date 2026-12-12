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
import dev.meydan.ui.metro.shell.LocalMetroNavigator
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.MetroPage
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.widgets.MetroTile

/** The system page: eight tiles, two columns, in the spec order. */
@Composable
fun SystemPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val navigator = LocalMetroNavigator.current
    val appName = stringResource(R.string.app_name)

    val settingsPage = MetroPage(
        title = stringResource(R.string.page_settings),
        appName = appName,
        menuItems = listOf(
            stringResource(R.string.menu_system_files),
            stringResource(R.string.menu_gpu_driver_management),
            stringResource(R.string.menu_share_log),
        ),
        content = { SettingsPage(it) },
    )
    val graphicsPage = MetroPage(
        title = stringResource(R.string.page_graphics),
        appName = appName,
        menuItems = listOf(stringResource(R.string.menu_gpu_driver_management)),
        content = { GraphicsPage(it) },
    )
    val audioPage = MetroPage(
        title = stringResource(R.string.page_audio),
        appName = appName,
        menuItems = listOf(stringResource(R.string.menu_share_log)),
        content = { AudioPage(it) },
    )
    val themePage = MetroPage(
        title = stringResource(R.string.page_theme),
        appName = appName,
        showTitle = false,
        content = { ThemePage(it) },
    )

    val tiles: List<Pair<String, () -> Unit>> = listOf(
        stringResource(R.string.tile_settings) to { navigator?.push(settingsPage) },
        stringResource(R.string.tile_graphics) to { navigator?.push(graphicsPage) },
        stringResource(R.string.tile_controls) to {},
        stringResource(R.string.tile_audio) to { navigator?.push(audioPage) },
        stringResource(R.string.tile_gpu_driver) to {},
        stringResource(R.string.tile_system_files) to {},
        stringResource(R.string.tile_theme) to { navigator?.push(themePage) },
        stringResource(R.string.tile_home) to {},
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        Column(
            modifier = Modifier.padding(horizontal = m.contentMargin),
            verticalArrangement = Arrangement.spacedBy(m.tileGap),
        ) {
            tiles.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(m.tileGap)) {
                    pair.forEach { (label, action) ->
                        MetroTile(label = label, onClick = action)
                    }
                }
            }
        }
    }
}
