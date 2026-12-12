package dev.meydan.ui.metro.shell

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.widgets.BarCircle
import dev.meydan.ui.metro.widgets.MetroAppBar
import dev.meydan.ui.metro.widgets.MetroLabel
import kotlin.math.roundToInt

/** One top-level page of the shell. */
class MetroPage(
    val title: String,
    val appName: String,
    val showTitle: Boolean = true,
    val circles: List<BarCircle> = emptyList(),
    val menuItems: List<String> = emptyList(),
    val onMenuItem: (Int) -> Unit = {},
    val content: @Composable (Modifier) -> Unit,
)

/**
 * The shell. The caps app name is fixed. The big titles sit in one endless
 * strip: the last page swipes on to the first. While the strip moves, only the
 * neighbour title is visible, at 0.4 white. The app bar never moves.
 *
 * The first row sits under the big title. Scrolling moves the list under the
 * title, lifts the title away, fades the caps name in, and tilts and squeezes
 * the content layer a little (5b, 5c, 5d).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MetroShell(pages: List<MetroPage>) {
    if (pages.isEmpty()) return
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val density = LocalDensity.current
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var position by remember { mutableFloatStateOf(0f) }
    var settled by remember { mutableIntStateOf(0) }
    var snapTarget by remember { mutableStateOf<Float?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(snapTarget) {
        val target = snapTarget ?: return@LaunchedEffect
        animate(
            initialValue = position,
            targetValue = target,
            animationSpec = tween(MetroTokens.headerSnap, easing = FastOutSlowInEasing),
        ) { value, _ -> position = value }
        settled = target.roundToInt()
        snapTarget = null
    }

    LaunchedEffect(settled) { menuOpen = false }

    val pageIndex = floorMod(settled, pages.size)
    val page = pages[pageIndex]
    val scrolls = remember { mutableMapOf<Int, ScrollState>() }
    val scroll = scrolls.getOrPut(pageIndex) { ScrollState(0) }
    val titleHeight = rememberMetroTitleHeight(page.title, enabled = page.showTitle)
    val titleHeightPx = with(density) { titleHeight.toPx() }
    val motion = rememberMetroScrollMotion(
        scroll = scroll,
        titleHeight = titleHeight,
        collapseEnabled = page.showTitle,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .clipToBounds(),
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val center = position.roundToInt()

        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(widthPx) {
                        var accumulated = 0f
                        var startPosition = 0f
                        detectHorizontalDragGestures(
                            onDragStart = {
                                accumulated = 0f
                                startPosition = position
                                snapTarget = null
                            },
                            onDragEnd = { snapTarget = position.roundToInt().toFloat() },
                            onDragCancel = { snapTarget = position.roundToInt().toFloat() },
                        ) { change, dragAmount ->
                            change.consume()
                            accumulated += dragAmount
                            position = (startPosition - accumulated / widthPx)
                                .coerceIn(settled - 1f, settled + 1f)
                        }
                    }
                    .padding(top = statusBar + m.headerTop),
            ) {
                MetroLabel(
                    text = page.appName.uppercase(),
                    sizeSp = MetroTokens.appNameSize,
                    color = c.text,
                    trackingEm = 0.1f,
                    modifier = Modifier
                        .padding(start = m.contentMargin)
                        .graphicsLayer { alpha = motion.appNameAlpha },
                )
            }
            Spacer(Modifier.height(m.appNameGap))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clipToBounds(),
            ) {
                CompositionLocalProvider(
                    LocalMetroPageScroll provides scroll,
                    LocalMetroPageHeaderInset provides titleHeight,
                    LocalOverscrollConfiguration provides null,
                ) {
                    page.content(
                        Modifier
                            .fillMaxSize()
                            .nestedScroll(motion.connection)
                            .graphicsLayer {
                                translationX = (settled - position) * widthPx
                                translationY = motion.translationY
                                val pageScale = motion.scale
                                scaleX = pageScale
                                scaleY = pageScale
                                rotationX = motion.rotationX
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                cameraDistance = m.dp(MetroTokens.cameraDistanceDp).toPx()
                            },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(titleHeight)
                        .clipToBounds()
                        .graphicsLayer {
                            translationY = -motion.progress * titleHeightPx
                            alpha = motion.titleAlpha
                        },
                ) {
                    for (offset in -1..1) {
                        val virtual = center + offset
                        val spec = pages[floorMod(virtual, pages.size)]
                        MetroLabel(
                            text = spec.title,
                            sizeSp = MetroTokens.titleSize,
                            color = c.text,
                            light = true,
                            modifier = Modifier
                                .padding(start = m.contentMargin)
                                .graphicsLayer {
                                    translationX = (virtual - position) * widthPx
                                    alpha = if (virtual == center) 1f else MetroTokens.neighbourTitleAlpha
                                },
                        )
                    }
                }
            }
        }

        MetroAppBar(
            circles = page.circles,
            menuItems = page.menuItems,
            isOpen = menuOpen,
            onOpenChange = { menuOpen = it },
            onMenuClick = page.onMenuItem,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        )
    }
}

private fun floorMod(value: Int, count: Int): Int {
    val rem = value % count
    return if (rem < 0) rem + count else rem
}
