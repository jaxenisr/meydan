package dev.meydan.ui.metro.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.graphicsLayer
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

/** A full page with its own header zone and app bar. */
@Composable
private fun PushedScreen(page: MetroPage) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var menuOpen by remember(page) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .clipToBounds(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBar + m.headerTop),
            ) {
                MetroLabel(
                    text = page.appName.uppercase(),
                    sizeSp = MetroTokens.appNameSize,
                    color = c.text.copy(alpha = MetroTokens.appNameAlphaRest),
                    trackingEm = 0.1f,
                    modifier = Modifier.padding(start = m.contentMargin),
                )
                if (page.showTitle) {
                    Spacer(Modifier.height(m.appNameGap))
                    MetroLabel(
                        text = page.title,
                        sizeSp = MetroTokens.titleSize,
                        color = c.text,
                        light = true,
                        modifier = Modifier.padding(start = m.contentMargin),
                    )
                }
            }
            page.content(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
            )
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
