package dev.meydan.ui.metro.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.meydan.ui.metro.LocalMetroMetrics
import dev.meydan.ui.metro.MetroTokens
import dev.meydan.ui.metro.R
import dev.meydan.ui.metro.widgets.MetroEmptyState
import dev.meydan.ui.metro.widgets.MetroTextBox

/** The library page. No file scan yet, so it shows the empty state. */
@Composable
fun LibraryPage(modifier: Modifier = Modifier) {
    val m = LocalMetroMetrics.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = m.appBarHeight + m.sectionTopGap),
    ) {
        Spacer(Modifier.height(m.headerGap))
        MetroTextBox(
            label = stringResource(R.string.action_search),
            value = "",
            modifier = Modifier.padding(horizontal = m.contentMargin),
        )
        Spacer(Modifier.height(m.sectionTopGap))
        Box(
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
        Spacer(Modifier.height(m.loadingDotRise + m.sectionTopGap))
    }
}
