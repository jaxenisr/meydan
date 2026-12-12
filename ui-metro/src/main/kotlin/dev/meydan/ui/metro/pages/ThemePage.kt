package dev.meydan.ui.metro.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import dev.meydan.ui.metro.LocalMetroAccent
import dev.meydan.ui.metro.LocalMetroColors
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.shell.LocalMetroNavigator
import dev.meydan.ui.metro.shell.LocalMetroPageHeaderInset
import dev.meydan.ui.metro.shell.MetroPage
import dev.meydan.ui.metro.shell.rememberMetroPageScrollState
import dev.meydan.ui.metro.theme.LocalMetroThemeController
import dev.meydan.ui.metro.widgets.MetroButton
import dev.meydan.ui.metro.widgets.MetroDropdown
import dev.meydan.ui.metro.widgets.MetroLabel

/** The theme page: paragraph, background field, accent field, one button. */
@Composable
fun ThemePage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val accent = LocalMetroAccent.current
    val controller = LocalMetroThemeController.current
    val navigator = LocalMetroNavigator.current
    val dark = controller?.state?.dark ?: true
    val names = stringArrayResource(R.array.accent_names)
    val accentIndex = MetroTokens.accentPalette.indexOfFirst { it == accent }.coerceAtLeast(0)

    val accentPage = MetroPage(
        title = stringResource(R.string.page_accent_colours),
        appName = stringResource(R.string.app_name),
        showTitle = false,
        content = { AccentColoursPage(it) },
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        AccentParagraph(accent = accent)
        Spacer(Modifier.height(m.sectionTopGap))
        MetroDropdown(
            label = stringResource(R.string.theme_background),
            selectedIndex = if (dark) 0 else 1,
            options = listOf(
                stringResource(R.string.theme_dark),
                stringResource(R.string.theme_light),
            ),
            onSelect = { controller?.setDark(it == 0) },
        )
        Spacer(Modifier.height(m.sectionTopGap))
        MetroLabel(
            text = stringResource(R.string.theme_accent_colour).uppercase(),
            sizeSp = MetroTokens.rowLabelSize,
            color = c.secondary,
            trackingEm = 0.1f,
        )
        Spacer(Modifier.height(m.rowGap))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(m.accentField)
                .border(m.textBoxBorder, c.text)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { navigator?.push(accentPage) }
                .padding(horizontal = m.textBoxPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(m.accentSwatch)
                    .background(accent),
            )
            Spacer(Modifier.width(m.textBoxPadding))
            MetroLabel(
                text = names.getOrNull(accentIndex).orEmpty(),
                sizeSp = MetroTokens.fieldTextSize,
                color = c.text,
            )
        }
        Spacer(Modifier.height(m.sectionTopGap))
        MetroButton(
            text = stringResource(R.string.theme_choose_photo),
            onClick = {},
        )
    }
}

@Composable
private fun AccentParagraph(accent: Color) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    val paragraph = stringResource(R.string.theme_paragraph)
    val word = "accent"
    val index = paragraph.indexOf(word)
    val text = buildAnnotatedString {
        if (index < 0) {
            append(paragraph)
        } else {
            append(paragraph.substring(0, index))
            withStyle(SpanStyle(color = accent)) { append(word) }
            append(paragraph.substring(index + word.length))
        }
    }
    BasicText(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        style = TextStyle(
            color = c.text,
            fontSize = m.sp(MetroTokens.rowDescriptionSize),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            lineHeight = m.sp(MetroTokens.rowDescriptionSize * MetroTokens.bodyLineHeight),
        ),
    )
}

/** The full accent grid: four square swatches per row, no radius. */
@Composable
fun AccentColoursPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val controller = LocalMetroThemeController.current
    val accent = LocalMetroAccent.current
    val navigator = LocalMetroNavigator.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        MetroTokens.accentPalette.chunked(MetroTokens.swatchColumns).forEach { row ->
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(m.swatchGap)) {
                row.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(m.swatchSize)
                            .background(color)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                controller?.setAccent(color)
                                navigator?.pop()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (color == accent) {
                            Canvas(modifier = Modifier.size(m.swatchSize / 2f)) {
                                val stroke = m.appBarStroke.toPx() * 2f
                                drawLine(
                                    color = Color.White,
                                    start = Offset(size.width * 0.18f, size.height * 0.52f),
                                    end = Offset(size.width * 0.42f, size.height * 0.76f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Square,
                                )
                                drawLine(
                                    color = Color.White,
                                    start = Offset(size.width * 0.42f, size.height * 0.76f),
                                    end = Offset(size.width * 0.84f, size.height * 0.22f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Square,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(m.swatchGap))
        }
    }
}

/** A plain scrollable page for the license text. */
@Composable
fun LicensesPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    val c = LocalMetroColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberMetroPageScrollState())
            .padding(horizontal = m.contentMargin)
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(LocalMetroPageHeaderInset.current + m.headerGap))
        MetroLabel(
            text = stringResource(R.string.licenses_text),
            sizeSp = MetroTokens.rowDescriptionSize,
            color = c.text,
            maxLines = 400,
        )
    }
}
