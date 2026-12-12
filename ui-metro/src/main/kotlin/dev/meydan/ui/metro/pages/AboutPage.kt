package dev.meydan.ui.metro.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.shell.LocalMetroNavigator
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.MetroPage
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.widgets.MetroLabel
import dev.meydan.ui.metro.widgets.MetroTile

/** The about page: name, version, description, two wide tiles, copyright. */
@Composable
fun AboutPage(
    version: String,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val navigator = LocalMetroNavigator.current
    val uriHandler = LocalUriHandler.current
    val appName = stringResource(R.string.app_name)
    val sourceUrl = stringResource(R.string.about_source)
    val licensesPage = MetroPage(
        title = stringResource(R.string.page_licenses),
        appName = appName,
        content = { LicensesPage(it) },
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        MetroLabel(
            text = stringResource(R.string.app_name),
            sizeSp = MetroTokens.wordmarkSize,
            color = c.text,
            light = true,
        )
        Spacer(Modifier.height(m.rowGap))
        MetroLabel(
            text = stringResource(R.string.about_version, version),
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.secondary,
        )
        Spacer(Modifier.height(m.rowGap))
        MetroLabel(
            text = stringResource(R.string.about_description),
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.text,
            maxLines = 2,
        )
        Spacer(Modifier.height(m.sectionTopGap))
        MetroTile(
            label = stringResource(R.string.tile_licenses),
            onClick = { navigator?.push(licensesPage) },
            wide = true,
        )
        Spacer(Modifier.height(m.tileGap))
        MetroTile(
            label = stringResource(R.string.tile_source_code),
            onClick = { runCatching { uriHandler.openUri(sourceUrl) } },
            wide = true,
        )
        Spacer(Modifier.height(m.sectionTopGap))
        MetroLabel(
            text = stringResource(R.string.about_copyright),
            sizeSp = MetroTokens.captionSize,
            color = c.secondary,
            maxLines = 2,
        )
    }
}
