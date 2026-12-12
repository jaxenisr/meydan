package dev.meydan.ui.metro.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.widgets.MetroAppBar
import dev.meydan.ui.metro.widgets.MetroLabel

/** One pushed page with its own transition progress. */
class NavEntry(val page: MetroPage) {
    val progress = Animatable(0f)
}

/** A small stack. One level per pushed page. No fragments, no library. */
class MetroNavigator {
    val stack: SnapshotStateList<NavEntry> = mutableStateListOf()
    val closing: SnapshotStateList<NavEntry> = mutableStateListOf()

    fun push(page: MetroPage) {
        stack.add(NavEntry(page))
    }

    fun pop() {
        if (stack.isEmpty() || closing.isNotEmpty()) return
        val entry = stack.removeAt(stack.lastIndex)
        closing.add(entry)
    }

    fun finishClosing(entry: NavEntry) {
        closing.remove(entry)
    }
}

val LocalMetroNavigator = staticCompositionLocalOf<MetroNavigator?> { null }

/**
 * Draws the pushed pages above the shell. A new page comes in from the right
 * at `pageInAlpha` and lands. Back sends the page out to the right with the
 * page out curve, then removes it.
 */
@Composable
fun MetroPushedPages(navigator: MetroNavigator) {
    BackHandler(enabled = navigator.stack.isNotEmpty()) { navigator.pop() }
    if (navigator.stack.isEmpty() && navigator.closing.isEmpty()) return

    Box(modifier = Modifier.fillMaxSize()) {
        navigator.stack.forEach { entry ->
            val progress by entry.progress.asState()
            LaunchedEffect(entry) {
                if (entry.progress.value < 1f) {
                    entry.progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(MetroTokens.pageInDuration, easing = MetroTokens.pageInCurve),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = (1f - progress) * size.width * MetroTokens.pageInOffset
                        alpha = MetroTokens.pageInAlpha + (1f - MetroTokens.pageInAlpha) * progress
                        rotationY = (1f - progress) * -MetroTokens.pageTilt
                    },
            ) {
                PushedScreen(entry.page)
            }
        }
        navigator.closing.forEach { entry ->
            val progress by entry.progress.asState()
            LaunchedEffect(entry) {
                entry.progress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(MetroTokens.pageOutDuration, easing = MetroTokens.pageOutCurve),
                )
                navigator.finishClosing(entry)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = (1f - progress) * size.width * MetroTokens.pageOutOffset
                        alpha = MetroTokens.pageInAlpha + (1f - MetroTokens.pageInAlpha) * progress
                        rotationY = (1f - progress) * -MetroTokens.pageTilt
                    },
            ) {
                PushedScreen(entry.page)
            }
        }
    }
}

/** A full page with its own header zone, scroll motion and app bar. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PushedScreen(page: MetroPage) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val density = LocalDensity.current
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var menuOpen by remember(page) { mutableStateOf(false) }
    val scroll = remember(page) { ScrollState(0) }
    val titleHeight = rememberMetroTitleHeight(page.title, enabled = page.showTitle)
    val titleHeightPx = with(density) { titleHeight.toPx() }
    val motion = rememberMetroScrollMotion(
        scroll = scroll,
        titleHeight = titleHeight,
        collapseEnabled = page.showTitle,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .clipToBounds(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MetroLabel(
                text = page.appName.uppercase(),
                sizeSp = MetroTokens.appNameSize,
                color = c.text,
                trackingEm = 0.1f,
                modifier = Modifier
                    .padding(top = statusBar + m.headerTop, start = m.contentMargin)
                    .graphicsLayer { alpha = motion.appNameAlpha },
            )
            if (page.showTitle) {
                Spacer(Modifier.height(m.appNameGap))
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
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
                if (page.showTitle) {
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
                        MetroLabel(
                            text = page.title,
                            sizeSp = MetroTokens.titleSize,
                            color = c.text,
                            light = true,
                            modifier = Modifier.padding(start = m.contentMargin),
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
