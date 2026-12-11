package dev.meydan.ui.metro.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R

/** The long press menu. Dark box, 1 dp border, 48 rows, 20 text. */
@Composable
fun MetroContextMenu(
    items: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(
        modifier = modifier
            .widthIn(min = m.tileSize)
            .background(c.menuFill)
            .border(m.appBarStroke, c.border),
    ) {
        items.forEachIndexed { index, item ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(m.contextItem)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(index) }
                    .padding(start = m.contextItemPad),
                contentAlignment = Alignment.CenterStart,
            ) {
                MetroLabel(
                    text = item.lowercase(),
                    sizeSp = MetroTokens.contextItemTextSize,
                    color = c.text,
                )
            }
        }
    }
}

/** Black panel, no card. Title 30, message 20, buttons in one row. */
@Composable
fun MetroMessageDialog(
    title: String,
    message: String,
    buttons: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = m.dialogSideMargin)
            .background(c.background)
            .padding(m.dialogSidePad),
    ) {
        MetroLabel(text = title, sizeSp = MetroTokens.dialogTitleSize, color = c.text, light = true)
        Spacer(Modifier.height(m.rowGap))
        MetroLabel(
            text = message,
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.text,
            maxLines = 4,
        )
        if (buttons.isNotEmpty()) {
            Spacer(Modifier.height(m.sectionTopGap))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(m.rowGap, Alignment.End),
            ) {
                buttons.forEach { (label, action) ->
                    MetroButton(text = label, onClick = action)
                }
            }
        }
    }
}

/**
 * A message panel on a page that is already open. It sits at the top, does not
 * cover the page, and has one close button.
 */
@Composable
fun MetroMessagePanel(
    title: String,
    message: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = m.contentMargin)
            .background(c.background)
            .padding(m.contentMargin),
    ) {
        MetroLabel(text = title, sizeSp = MetroTokens.appNameSize, color = c.text)
        Spacer(Modifier.height(m.dialogGap))
        MetroLabel(
            text = message,
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.text.copy(alpha = MetroTokens.rowDescriptionAlpha),
            maxLines = 3,
        )
        Spacer(Modifier.height(m.rowGap))
        MetroButton(text = stringResource(R.string.close), onClick = onClose)
    }
}

/** A dark box at the top. Fade only, no slide. */
@Composable
fun MetroToast(
    text: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(MetroTokens.splashFade)),
        exit = fadeOut(tween(MetroTokens.splashFade)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.menuFill)
                .padding(horizontal = m.contentMargin, vertical = m.textBoxPadding),
        ) {
            MetroLabel(text = text, sizeSp = MetroTokens.rowDescriptionSize, color = c.text)
        }
    }
}

/** Centered icon, one title line, one gray line. */
@Composable
fun MetroEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        icon()
        Spacer(Modifier.height(m.rowGap))
        MetroLabel(text = title, sizeSp = MetroTokens.rowDescriptionSize, color = c.text)
        Spacer(Modifier.height(m.dialogGap))
        MetroLabel(
            text = message,
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.secondary,
            maxLines = 2,
        )
    }
}

/** A dark strip under the header with a 4 dp accent bar at the left. */
@Composable
fun MetroErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.menuFill)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .height(m.tapTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(m.errorBarWidth)
                .height(m.tapTarget)
                .background(accent),
        )
        Spacer(Modifier.width(m.textBoxPadding))
        MetroLabel(
            text = message,
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.text,
            maxLines = 2,
        )
    }
}
