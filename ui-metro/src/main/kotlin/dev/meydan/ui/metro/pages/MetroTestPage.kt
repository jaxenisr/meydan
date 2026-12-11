package dev.meydan.ui.metro.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.widgets.BarCircle
import dev.meydan.ui.metro.widgets.BarGlyph
import dev.meydan.ui.metro.widgets.Glyph
import dev.meydan.ui.metro.widgets.GameSurface
import dev.meydan.ui.metro.widgets.MetroAppBar
import dev.meydan.ui.metro.widgets.MetroButton
import dev.meydan.ui.metro.widgets.MetroCheck
import dev.meydan.ui.metro.widgets.MetroContextMenu
import dev.meydan.ui.metro.widgets.MetroDropdown
import dev.meydan.ui.metro.widgets.MetroEmptyState
import dev.meydan.ui.metro.widgets.MetroErrorBanner
import dev.meydan.ui.metro.widgets.MetroHeaderZone
import dev.meydan.ui.metro.widgets.MetroLabel
import dev.meydan.ui.metro.widgets.MetroListRow
import dev.meydan.ui.metro.widgets.MetroMessageDialog
import dev.meydan.ui.metro.widgets.MetroProgressBar
import dev.meydan.ui.metro.widgets.MetroProgressDots
import dev.meydan.ui.metro.widgets.MetroRadio
import dev.meydan.ui.metro.widgets.MetroSectionHeader
import dev.meydan.ui.metro.widgets.MetroSlider
import dev.meydan.ui.metro.widgets.MetroTextBox
import dev.meydan.ui.metro.widgets.MetroTile
import dev.meydan.ui.metro.widgets.MetroToast
import dev.meydan.ui.metro.widgets.MetroToggle

/**
 * One page that shows every widget of the catalogue. This is the test page of
 * build step 4, not a product page.
 */
@Composable
fun MetroTestPage() {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current

    var toggleOn by remember { mutableStateOf(true) }
    var checked by remember { mutableStateOf(true) }
    var radioIndex by remember { mutableIntStateOf(0) }
    var sliderValue by remember { mutableFloatStateOf(0.4f) }
    var dropdownIndex by remember { mutableIntStateOf(1) }
    var menuOpen by remember { mutableStateOf(false) }

    val options = listOf(
        stringResource(R.string.test_option_one),
        stringResource(R.string.test_option_two),
        stringResource(R.string.test_option_three),
        stringResource(R.string.test_option_four),
        stringResource(R.string.test_option_five),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = m.appBarHeight + m.sectionTopGap),
        ) {
            MetroHeaderZone(
                appName = stringResource(R.string.app_name),
                title = stringResource(R.string.test_widgets),
            )

            MetroSectionHeader(stringResource(R.string.test_buttons))
            Row(
                modifier = Modifier.padding(horizontal = m.contentMargin),
                horizontalArrangement = Arrangement.spacedBy(m.rowGap),
            ) {
                MetroButton(text = stringResource(R.string.test_open), onClick = {})
                MetroButton(text = stringResource(R.string.test_open), onClick = {}, enabled = false)
            }

            MetroSectionHeader(stringResource(R.string.test_toggle))
            Column(Modifier.padding(horizontal = m.contentMargin)) {
                MetroToggle(
                    label = stringResource(R.string.setting_accurate_multiplication),
                    checked = toggleOn,
                    onCheckedChange = { toggleOn = it },
                    valueText = stringResource(if (toggleOn) R.string.on else R.string.off),
                )
            }

            MetroSectionHeader(stringResource(R.string.test_fields))
            Column(
                modifier = Modifier.padding(horizontal = m.contentMargin),
                verticalArrangement = Arrangement.spacedBy(m.sectionTopGap),
            ) {
                MetroTextBox(
                    label = stringResource(R.string.test_text_box),
                    value = stringResource(R.string.test_value),
                )
                MetroDropdown(
                    label = stringResource(R.string.setting_texture_filter),
                    selectedIndex = dropdownIndex,
                    options = options,
                    onSelect = { dropdownIndex = it },
                )
            }

            MetroSectionHeader(stringResource(R.string.test_choice))
            Column(
                modifier = Modifier.padding(horizontal = m.contentMargin),
                verticalArrangement = Arrangement.spacedBy(m.dialogGap),
            ) {
                MetroCheck(
                    label = stringResource(R.string.test_check),
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
                MetroRadio(
                    label = stringResource(R.string.test_radio_one),
                    selected = radioIndex == 0,
                    onClick = { radioIndex = 0 },
                )
                MetroRadio(
                    label = stringResource(R.string.test_radio_two),
                    selected = radioIndex == 1,
                    onClick = { radioIndex = 1 },
                )
            }

            MetroSectionHeader(stringResource(R.string.test_slider))
            Column(Modifier.padding(horizontal = m.contentMargin)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    MetroLabel(
                        text = (sliderValue * 100).toInt().toString(),
                        sizeSp = MetroTokens.sliderValueSize,
                        color = c.text,
                        light = true,
                    )
                    MetroLabel(
                        text = stringResource(R.string.test_max),
                        sizeSp = MetroTokens.volumeMaxSize,
                        color = c.text.copy(alpha = MetroTokens.rowDescriptionAlpha),
                    )
                }
                Spacer(Modifier.height(m.rowGap))
                MetroSlider(
                    value = sliderValue,
                    onFractionChange = { sliderValue = it },
                    icon = { BarGlyph(Glyph.Square) },
                )
            }

            MetroSectionHeader(stringResource(R.string.test_tiles))
            Row(
                modifier = Modifier.padding(horizontal = m.contentMargin),
                horizontalArrangement = Arrangement.spacedBy(m.tileGap),
            ) {
                MetroTile(
                    label = stringResource(R.string.test_square_tile),
                    onClick = {},
                    icon = { BarGlyph(Glyph.Plus, modifier = Modifier.padding(m.tilePadding)) },
                )
                MetroTile(
                    label = stringResource(R.string.test_accent_tile),
                    onClick = {},
                    accentFill = true,
                    icon = { BarGlyph(Glyph.Square, modifier = Modifier.padding(m.tilePadding)) },
                )
            }
            Spacer(Modifier.height(m.tileGap))
            Box(Modifier.padding(horizontal = m.contentMargin)) {
                MetroTile(
                    label = stringResource(R.string.test_wide_tile),
                    onClick = {},
                    wide = true,
                    icon = { BarGlyph(Glyph.Refresh, modifier = Modifier.padding(m.tilePadding)) },
                )
            }

            MetroSectionHeader(stringResource(R.string.test_lists))
            MetroListRow(
                primary = stringResource(R.string.test_game_name),
                secondary = stringResource(R.string.test_game_subtitle),
                rightValue = "12",
                leading = {
                    Box(
                        Modifier
                            .height(m.listImage)
                            .fillMaxWidth(0.25f)
                            .background(c.tileFill),
                    )
                },
                showChevron = true,
                onClick = {},
            )
            MetroListRow(
                primary = stringResource(R.string.page_settings),
                leading = { BarGlyph(Glyph.Square) },
                showChevron = true,
                onClick = {},
            )

            MetroSectionHeader(stringResource(R.string.test_progress))
            Column(Modifier.padding(horizontal = m.contentMargin)) {
                MetroProgressBar(progress = null)
                Spacer(Modifier.height(m.rowGap))
                MetroProgressBar(progress = 0.4f)
            }

            MetroSectionHeader(stringResource(R.string.test_overlays))
            Column(
                modifier = Modifier.padding(horizontal = m.contentMargin),
                verticalArrangement = Arrangement.spacedBy(m.sectionTopGap),
            ) {
                MetroContextMenu(
                    items = listOf(
                        stringResource(R.string.menu_play),
                        stringResource(R.string.menu_favorite),
                        stringResource(R.string.menu_remove),
                        stringResource(R.string.menu_properties),
                    ),
                    onSelect = {},
                )
                MetroMessageDialog(
                    title = stringResource(R.string.app_name),
                    message = stringResource(R.string.test_dialog_message),
                    buttons = listOf(
                        stringResource(R.string.close) to {},
                        stringResource(R.string.ok) to {},
                    ),
                )
                MetroToast(text = stringResource(R.string.test_toast), visible = true)
                MetroErrorBanner(message = stringResource(R.string.test_error), onDismiss = {})
                MetroEmptyState(
                    title = stringResource(R.string.test_empty_title),
                    message = stringResource(R.string.test_empty_message),
                )
            }

            MetroSectionHeader(stringResource(R.string.test_loading))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = m.rowGap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MetroProgressDots()
                Spacer(Modifier.height(m.loadingDotRise))
                MetroLabel(
                    text = stringResource(R.string.loading),
                    sizeSp = MetroTokens.loadingTextSize,
                    color = c.text,
                    light = true,
                )
            }

            MetroSectionHeader(stringResource(R.string.test_game_picture))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(m.tileSize),
            ) {
                GameSurface()
            }
        }

        MetroAppBar(
            circles = listOf(
                BarCircle(
                    label = stringResource(R.string.action_install_cia),
                    onClick = {},
                    icon = { BarGlyph(Glyph.Plus) },
                ),
                BarCircle(
                    label = stringResource(R.string.action_refresh),
                    onClick = {},
                    icon = { BarGlyph(Glyph.Refresh) },
                ),
            ),
            menuItems = listOf(
                stringResource(R.string.menu_system_files),
                stringResource(R.string.menu_gpu_driver_management),
            ),
            isOpen = menuOpen,
            onOpenChange = { menuOpen = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
