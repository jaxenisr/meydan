package dev.meydan.ui.metro.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.shell.LocalMetroNavigator
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.MetroPage
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.widgets.MetroSettingsRow
import dev.meydan.ui.metro.widgets.MetroSwitch

/** The settings page: grouped rows, no dividers. */
@Composable
fun SettingsPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val navigator = LocalMetroNavigator.current
    val appName = stringResource(R.string.app_name)
    var accurate by remember { mutableStateOf(true) }

    val graphicsPage = MetroPage(
        title = stringResource(R.string.page_graphics),
        appName = appName,
        menuItems = listOf(
            stringResource(R.string.menu_system_files),
            stringResource(R.string.menu_gpu_driver_management),
        ),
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        MetroSettingsRow(
            label = stringResource(R.string.setting_internal_resolution),
            value = stringResource(R.string.value_native),
            showChevron = true,
            onClick = { navigator?.push(graphicsPage) },
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_accurate_multiplication),
            description = stringResource(R.string.setting_use_accurate_multiplication),
            control = {
                MetroSwitch(checked = accurate, onCheckedChange = { accurate = it })
            },
            onClick = { accurate = !accurate },
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_texture_filter),
            value = stringResource(R.string.value_linear),
            showChevron = true,
            onClick = { navigator?.push(graphicsPage) },
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_system_gpu_driver),
            value = stringResource(R.string.value_system),
            showChevron = true,
            onClick = { navigator?.push(graphicsPage) },
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_choose_user_directory),
            description = stringResource(R.string.setting_change_emulator_settings),
            showChevron = true,
            onClick = {},
        )
        MetroSettingsRow(
            label = stringResource(R.string.page_audio),
            showChevron = true,
            onClick = { navigator?.push(audioPage) },
        )
        MetroSettingsRow(
            label = stringResource(R.string.page_theme),
            showChevron = true,
            onClick = { navigator?.push(themePage) },
        )
    }
}

/** The graphics page keeps the same row language. */
@Composable
fun GraphicsPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    var accurate by remember { mutableStateOf(true) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        MetroSettingsRow(
            label = stringResource(R.string.setting_internal_resolution),
            value = stringResource(R.string.value_native),
            showChevron = true,
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_accurate_multiplication),
            description = stringResource(R.string.setting_use_accurate_multiplication),
            control = { MetroSwitch(checked = accurate, onCheckedChange = { accurate = it }) },
            onClick = { accurate = !accurate },
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_texture_filter),
            value = stringResource(R.string.value_linear),
            showChevron = true,
        )
        MetroSettingsRow(
            label = stringResource(R.string.setting_system_gpu_driver),
            value = stringResource(R.string.value_system),
            showChevron = true,
        )
    }
}
