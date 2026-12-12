package dev.meydan.ui.metro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.library.rememberMetroLibrary
import dev.meydan.ui.metro.pages.AboutPage
import dev.meydan.ui.metro.pages.LibraryPage
import dev.meydan.ui.metro.pages.SystemPage
import dev.meydan.ui.metro.settings.LocalMetroAppSettings
import dev.meydan.ui.metro.settings.MetroAppSettingsController
import dev.meydan.ui.metro.settings.MetroAppSettingsStore
import dev.meydan.ui.metro.shell.LocalMetroNavigator
import dev.meydan.ui.metro.shell.MetroNavigator
import dev.meydan.ui.metro.shell.MetroPage
import dev.meydan.ui.metro.shell.MetroPushedPages
import dev.meydan.ui.metro.shell.MetroShell
import dev.meydan.ui.metro.theme.LocalMetroThemeController
import dev.meydan.ui.metro.theme.MetroSettingsStore
import dev.meydan.ui.metro.theme.MetroThemeController
import dev.meydan.ui.metro.widgets.BarCircle
import dev.meydan.ui.metro.widgets.BarGlyph
import dev.meydan.ui.metro.widgets.Glyph
import kotlinx.coroutines.launch

/**
 * The one entry point of the UI. It owns the scale factor, the saved theme and
 * the page stack. The app module calls it and does nothing else.
 */
@Composable
fun MetroApp(version: String = "0.1.0") {
    val context = LocalContext.current
    val controller = remember { MetroThemeController(MetroSettingsStore.load(context)) }
    LaunchedEffect(controller.state) {
        MetroSettingsStore.save(context, controller.state)
    }
    val emulator = remember {
        MetroAppSettingsController(MetroAppSettingsStore.load(context))
    }
    LaunchedEffect(emulator.state) {
        MetroAppSettingsStore.save(context, emulator.state)
    }
    val navigator = remember { MetroNavigator() }
    val library = rememberMetroLibrary()
    val libraryScope = rememberCoroutineScope()
    val colors = if (controller.state.dark) DarkColors else LightColors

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
            LocalMetroAccent provides controller.state.accent,
            LocalMetroNavigator provides navigator,
            LocalMetroThemeController provides controller,
            LocalMetroAppSettings provides emulator,
        ) {
            MetroShell(
                pages = listOf(
                    MetroPage(
                        title = stringResource(R.string.page_system),
                        appName = stringResource(R.string.app_name),
                        menuItems = listOf(
                            stringResource(R.string.menu_system_files),
                            stringResource(R.string.menu_gpu_driver_management),
                            stringResource(R.string.menu_share_log),
                        ),
                        content = { modifier -> SystemPage(modifier) },
                    ),
                    MetroPage(
                        title = stringResource(R.string.page_library),
                        appName = stringResource(R.string.app_name),
                        circles = listOf(
                            BarCircle(
                                label = stringResource(R.string.action_install_cia),
                                onClick = library.openInstaller,
                                icon = { BarGlyph(Glyph.Plus) },
                            ),
                            BarCircle(
                                label = stringResource(R.string.action_refresh),
                                onClick = {
                                    libraryScope.launch { library.controller.refresh() }
                                },
                                icon = { BarGlyph(Glyph.Refresh) },
                            ),
                        ),
                        menuItems = listOf(
                            stringResource(R.string.menu_install_cia_file),
                            stringResource(R.string.menu_system_files),
                        ),
                        onMenuItem = { index ->
                            if (index == 0) library.openInstaller()
                        },
                        content = { modifier ->
                            LibraryPage(controller = library.controller, modifier = modifier)
                        },
                    ),
                    MetroPage(
                        title = stringResource(R.string.page_about),
                        appName = stringResource(R.string.app_name),
                        content = { modifier -> AboutPage(version = version, modifier = modifier) },
                    ),
                ),
            )
            MetroPushedPages(navigator)
        }
    }
}
