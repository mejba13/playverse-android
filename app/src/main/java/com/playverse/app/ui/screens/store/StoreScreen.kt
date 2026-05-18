package com.playverse.app.ui.screens.store

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.R
import com.playverse.app.data.model.Game
import com.playverse.app.ui.components.CartIconButton
import com.playverse.app.ui.components.GameCard
import com.playverse.app.ui.components.PillTabRow
import com.playverse.app.ui.components.SectionHeader
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Store — three horizontal carousel rows (Brand new, Reserve upcoming, Try
 * before buy) under a tab row (Latest / Curated / Exclusive). The tab swap
 * doesn't actually re-source data right now — the rows stay constant — but
 * we still cross-fade so the chrome feels responsive.
 */
@Composable
fun StoreScreen(
    onGameClick: (Game) -> Unit,
    onCartClick: () -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: StoreViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val tabLabels = StoreTab.entries.map { stringResource(it.labelRes) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = contentBottomPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item { Spacer(Modifier.height(12.dp)) }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.store_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                CartIconButton(count = state.cartCount, onClick = onCartClick)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            PillTabRow(
                labels = tabLabels,
                selectedIndex = state.selectedTab.ordinal,
                onSelect = { viewModel.selectTab(StoreTab.entries[it]) },
            )
        }
        item { Spacer(Modifier.height(28.dp)) }

        item {
            AnimatedContent(
                targetState = state.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "store-tab-swap",
            ) { _ ->
                Column {
                    StoreSection(
                        title    = stringResource(R.string.store_section_brand_new),
                        games    = state.brandNew,
                        badge    = stringResource(R.string.badge_free_trial),
                        showPrice = false,
                        onGameClick = onGameClick,
                    )
                    Spacer(Modifier.height(32.dp))
                    StoreSection(
                        title    = stringResource(R.string.store_section_reserve),
                        games    = state.reserveUpcoming,
                        badge    = stringResource(R.string.badge_pre_order),
                        showPrice = true,
                        onGameClick = onGameClick,
                    )
                    Spacer(Modifier.height(32.dp))
                    StoreSection(
                        title    = stringResource(R.string.store_section_try),
                        games    = state.tryBeforeBuy,
                        badge    = null,
                        showPrice = false,
                        onGameClick = onGameClick,
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun StoreSection(
    title: String,
    games: List<Game>,
    badge: String?,
    showPrice: Boolean,
    onGameClick: (Game) -> Unit,
) {
    Column {
        SectionHeader(
            title = title,
            onSeeAllClick = {},
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = games, key = { it.id }) { game ->
                GameCard(
                    game     = game,
                    onClick  = { onGameClick(game) },
                    badge    = badge,
                    showPrice = showPrice,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun StoreScreenPreview() {
    PlayVerseTheme { StoreScreen(onGameClick = {}) }
}
