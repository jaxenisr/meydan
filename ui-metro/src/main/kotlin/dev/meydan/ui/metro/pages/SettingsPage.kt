package dev.meydan.ui.metro.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.settings.LocalMetroAppSettings
import dev.meydan.ui.metro.settings.MetroAppSettings
import dev.meydan.ui.metro.settings.MetroAppSettingsController
import dev.meydan.ui.metro.shell.LocalMetroNavigator
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.MetroNavigator
import dev.meydan.ui.metro.shell.MetroPage
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.widgets.MetroListPickerPage
import dev.meydan.ui.metro.widgets.MetroSettingsRow
import dev.meydan.ui.metro.widgets.MetroSwitch

/** The settings page: grouped rows, no dividers. */
@Composable
fun SettingsPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val navigator = LocalMetroNavigator.current
    val settings = LocalMetroAppSettings.current
    val state = settings?.state ?: MetroAppSettings()
    val appName = stringResource(R.string.app_name)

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
        EmulatorRows(
            appName = appName,
            navigator = navigator,
            controller = settings,
            state = state,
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
    val settings = LocalMetroAppSettings.current
    val state = settings?.state ?: MetroAppSettings()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        EmulatorRows(
            appName = stringResource(R.string.app_name),
            navigator = LocalMetroNavigator.current,
            controller = settings,
            state = state,
        )
    }
}

/**
 * The four emulator rows. The two pages share them, so the labels, the values
 * and the pickers cannot drift apart.
 */
@Composable
private fun EmulatorRows(
    appName: String,
    navigator: MetroNavigator?,
    controller: MetroAppSettingsController?,
    state: MetroAppSettings,
) {
    val resolutions = stringArrayResource(R.array.resolution_options).toList()
    val filters = stringArrayResource(R.array.texture_filter_options).toList()
    val drivers = stringArrayResource(R.array.gpu_driver_options).toList()

    val resolutionPage = MetroPage(
        title = stringResource(R.string.setting_internal_resolution),
        appName = appName,
        content = {
            MetroListPickerPage(
                options = resolutions,
                selectedIndex = state.resolution,
                onSelect = { index ->
                    controller?.setResolution(index)
                    navigator?.pop()
                },
                modifier = it,
            )
        },
    )
    val filterPage = MetroPage(
        title = stringResource(R.string.setting_texture_filter),
        appName = appName,
        content = {
            MetroListPickerPage(
                options = filters,
                selectedIndex = state.textureFilter,
                onSelect = { index ->
                    controller?.setTextureFilter(index)
                    navigator?.pop()
                },
                modifier = it,
            )
        },
    )
    val driverPage = MetroPage(
        title = stringResource(R.string.setting_system_gpu_driver),
        appName = appName,
        content = {
            MetroListPickerPage(
                options = drivers,
                selectedIndex = state.gpuDriver,
                onSelect = { index ->
                    controller?.setGpuDriver(index)
                    navigator?.pop()
                },
                modifier = it,
            )
        },
    )

    MetroSettingsRow(
        label = stringResource(R.string.setting_internal_resolution),
        value = resolutions.getOrElse(state.resolution) { resolutions.first() },
        showChevron = true,
        onClick = { navigator?.push(resolutionPage) },
    )
    MetroSettingsRow(
        label = stringResource(R.string.setting_accurate_multiplication),
        description = stringResource(R.string.setting_use_accurate_multiplication),
        control = {
            MetroSwitch(
                checked = state.accurateMultiplication,
                onCheckedChange = { controller?.setAccurate(it) },
            )
        },
        onClick = { controller?.setAccurate(!state.accurateMultiplication) },
    )
    MetroSettingsRow(
        label = stringResource(R.string.setting_texture_filter),
        value = filters.getOrElse(state.textureFilter) { filters.first() },
        showChevron = true,
        onClick = { navigator?.push(filterPage) },
    )
    MetroSettingsRow(
        label = stringResource(R.string.setting_system_gpu_driver),
        value = drivers.getOrElse(state.gpuDriver) { drivers.first() },
        showChevron = true,
        onClick = { navigator?.push(driverPage) },
    )
}
