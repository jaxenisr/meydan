package dev.meydan.ui.metro.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.library.LibraryNotice
import dev.meydan.ui.metro.library.MetroGame
import dev.meydan.ui.metro.library.MetroLibraryController
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.widgets.MetroContextMenu
import dev.meydan.ui.metro.widgets.MetroEmptyState
import dev.meydan.ui.metro.widgets.MetroLabel
import dev.meydan.ui.metro.widgets.MetroListRow
import dev.meydan.ui.metro.widgets.MetroMessageDialog
import dev.meydan.ui.metro.widgets.MetroSearchBox
import dev.meydan.ui.metro.widgets.MetroToast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private sealed interface LibraryDialog {
    val game: MetroGame

    data class Remove(override val game: MetroGame) : LibraryDialog
    data class Properties(override val game: MetroGame) : LibraryDialog
}

/** The library: search, real game files, long-press menu, empty state. */
@Composable
fun LibraryPage(
    controller: MetroLibraryController,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val accent = LocalMetroAccent.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var query by rememberSaveable { mutableStateOf("") }
    var menuPath by remember { mutableStateOf<String?>(null) }
    var dialog by remember { mutableStateOf<LibraryDialog?>(null) }
    val rowTops = remember { mutableStateMapOf<String, Float>() }
    var pageTop by remember { mutableFloatStateOf(0f) }

    val games = controller.games
    val menuGame = games.firstOrNull { it.path == menuPath }
    val favorite = menuGame?.let { controller.isFavorite(it) } == true
    val filtered = remember(games, query) {
        val term = query.trim()
        if (term.isEmpty()) games else games.filter { it.title.contains(term, ignoreCase = true) }
    }

    LaunchedEffect(games) {
        if (menuPath != null && games.none { it.path == menuPath }) menuPath = null
    }
    LaunchedEffect(controller.notice) {
        if (controller.notice != null) {
            delay(MetroTokens.toastLife.toLong())
            controller.clearNotice()
        }
    }

    val noticeText = when (controller.notice) {
        LibraryNotice.Installed -> stringResource(R.string.library_notice_installed)
        LibraryNotice.NotAGame -> stringResource(R.string.library_notice_not_a_game)
        LibraryNotice.InstallFailed -> stringResource(R.string.library_notice_install_failed)
        LibraryNotice.CoreMissing -> stringResource(R.string.library_notice_core_missing)
        LibraryNotice.Removed -> stringResource(R.string.library_notice_removed)
        LibraryNotice.RemoveFailed -> stringResource(R.string.library_notice_remove_failed)
        null -> null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { pageTop = it.positionInRoot().y },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberMetroPageScrollState())
                .padding(bottom = m.appBarHeight + m.sectionTopGap),
        ) {
            Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
            MetroSearchBox(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.action_search),
                modifier = Modifier.padding(horizontal = m.contentMargin),
            )
            Spacer(Modifier.height(m.sectionTopGap))
            when {
                games.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = m.contentMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    MetroEmptyState(
                        title = stringResource(R.string.page_library),
                        message = stringResource(R.string.library_empty),
                    )
                }
                filtered.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = m.contentMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    MetroEmptyState(
                        title = stringResource(R.string.page_library),
                        message = stringResource(R.string.library_no_match),
                    )
                }
                else -> Column(modifier = Modifier.fillMaxWidth()) {
                    filtered.forEach { game ->
                        Box(
                            modifier = Modifier.onGloballyPositioned {
                                rowTops[game.path] = it.positionInRoot().y
                            },
                        ) {
                            MetroListRow(
                                primary = game.title,
                                secondary = sizeText(game.sizeBytes),
                                rightValue = "0",
                                leading = { GameCover(title = game.title, fill = accent) },
                                onClick = { controller.showCoreMissing() },
                                onLongClick = { menuPath = game.path },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(m.sectionTopGap))
        }

        if (noticeText != null) {
            MetroToast(
                text = noticeText,
                visible = true,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }

        if (menuGame != null) {
            val items = listOf(
                stringResource(R.string.menu_play),
                stringResource(
                    if (favorite) R.string.library_unfavorite else R.string.menu_favorite,
                ),
                stringResource(R.string.menu_remove),
                stringResource(R.string.menu_properties),
            )
            val menuHeightPx = with(density) { (m.contextItem * items.size).toPx() }
            val menuTopPx = (rowTops[menuGame.path] ?: pageTop) - pageTop - menuHeightPx

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { menuPath = null },
            )
            MetroContextMenu(
                items = items,
                onSelect = { index ->
                    val game = menuGame
                    menuPath = null
                    when (index) {
                        0 -> controller.showCoreMissing()
                        1 -> controller.toggleFavorite(game)
                        2 -> dialog = LibraryDialog.Remove(game)
                        3 -> dialog = LibraryDialog.Properties(game)
                    }
                },
                modifier = Modifier
                    .offset { IntOffset(0, menuTopPx.coerceAtLeast(0f).roundToInt()) }
                    .zIndex(2f),
            )
        }

        dialog?.let { current ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = MetroTokens.overlayDim))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { dialog = null },
                contentAlignment = Alignment.Center,
            ) {
                when (current) {
                    is LibraryDialog.Remove -> MetroMessageDialog(
                        title = stringResource(R.string.menu_remove),
                        message = stringResource(
                            R.string.library_remove_question,
                            current.game.title,
                        ),
                        buttons = listOf(
                            stringResource(R.string.cancel) to { dialog = null },
                            stringResource(R.string.menu_remove) to {
                                val game = current.game
                                dialog = null
                                scope.launch { controller.remove(game) }
                            },
                        ),
                    )
                    is LibraryDialog.Properties -> {
                        val fileLabel = stringResource(R.string.library_properties_file)
                        val sizeLabel = stringResource(R.string.library_properties_size)
                        val pathLabel = stringResource(R.string.library_properties_path)
                        val sizeValue = sizeText(current.game.sizeBytes)
                        MetroMessageDialog(
                            title = stringResource(R.string.menu_properties),
                            message = buildString {
                                append(fileLabel).append(": ").append(current.game.title)
                                append("\n")
                                append(sizeLabel).append(": ").append(sizeValue)
                                append("\n")
                                append(pathLabel).append(": ").append(current.game.path)
                            },
                            buttons = listOf(
                                stringResource(R.string.close) to { dialog = null },
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCover(title: String, fill: Color) {
    val m = LocalMetroMetrics.current
    Box(
        modifier = Modifier
            .size(m.listImage)
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        MetroLabel(
            text = title.take(1).uppercase(),
            sizeSp = MetroTokens.listPrimarySize,
            color = Color.White,
            light = true,
        )
    }
}

@Composable
private fun sizeText(bytes: Long): String {
    val megabytes = bytes / (1024f * 1024f)
    return if (megabytes >= 1024f) {
        stringResource(
            R.string.library_size_gb,
            String.format(Locale.US, "%.1f", megabytes / 1024f),
        )
    } else {
        stringResource(
            R.string.library_size_mb,
            String.format(Locale.US, "%.1f", megabytes),
        )
    }
}
