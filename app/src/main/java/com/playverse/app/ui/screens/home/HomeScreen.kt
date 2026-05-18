package com.playverse.app.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.R
import com.playverse.app.data.model.Game
import com.playverse.app.ui.components.CartIconButton
import com.playverse.app.ui.components.FeaturedBanner
import com.playverse.app.ui.components.FilterChipRow
import com.playverse.app.ui.components.GameCard
import com.playverse.app.ui.components.GameListItem
import com.playverse.app.ui.components.SectionHeader
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Home — the primary surface of PlayVerse.
 *
 * Top to bottom: brand pill + search + cart icons, hero headline + tagline,
 * category chips, banner pager, then optional personal rails (Continue
 * playing, Recently viewed) and the popular-games list. Personal rails only
 * render when their backing list is non-empty.
 */
@Composable
fun HomeScreen(
    onGameClick: (Game) -> Unit,
    onSearchClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onCartClick: () -> Unit = {},
    onBannerClick: (String?) -> Unit = {},
    onSeeAllPopularClick: () -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = contentBottomPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            TopBar(
                onSearchClick    = onSearchClick,
                onFavoritesClick = onFavoritesClick,
                onCartClick      = onCartClick,
                cartCount        = state.cartCount,
            )
        }
        item { Spacer(Modifier.height(4.dp)) }
        item {
            Text(
                text = stringResource(R.string.home_hero_headline),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
        item {
            Text(
                text = stringResource(R.string.home_hero_sub),
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item { Spacer(Modifier.height(20.dp)) }
        item {
            FilterChipRow(
                categories = state.categories,
                selectedId = state.selectedCategoryId,
                onSelect   = viewModel::selectCategory,
            )
        }
        item { Spacer(Modifier.height(22.dp)) }
        item {
            FeaturedBanner(
                banners = state.banners,
                onBannerClick = { onBannerClick(it.linkedGameId) },
            )
        }

        if (state.continuePlaying.isNotEmpty()) {
            item { Spacer(Modifier.height(28.dp)) }
            item {
                SectionHeader(
                    title = stringResource(R.string.dashboard_section_continue),
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.continuePlaying, key = { "continue-${it.id}" }) { game ->
                        GameCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            badge = stringResource(R.string.cta_play),
                            showPrice = false,
                            cardWidth = 132.dp,
                        )
                    }
                }
            }
        }

        if (state.recentlyViewed.isNotEmpty()) {
            item { Spacer(Modifier.height(28.dp)) }
            item {
                SectionHeader(
                    title = stringResource(R.string.home_section_recent),
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.recentlyViewed, key = { "recent-${it.id}" }) { game ->
                        GameCard(
                            game = game,
                            onClick = { onGameClick(game) },
                            badge = null,
                            showPrice = false,
                            cardWidth = 132.dp,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(28.dp)) }
        item {
            SectionHeader(
                title = stringResource(R.string.home_section_popular),
                onSeeAllClick = onSeeAllPopularClick,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item { Spacer(Modifier.height(4.dp)) }

        item {
            AnimatedContent(
                targetState = state.selectedCategoryId to state.popular,
                transitionSpec = {
                    (fadeIn() + slideInVertically { it / 8 }) togetherWith fadeOut()
                },
                label = "popular-list-swap",
            ) { (_, games) ->
                Column {
                    if (games.isEmpty()) {
                        EmptyCategoryState()
                    } else {
                        games.forEach { game ->
                            GameListItem(
                                game     = game,
                                onClick  = { onGameClick(game) },
                                onBuyClick = { onGameClick(game) },
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun EmptyCategoryState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.home_empty_category),
            style = MaterialTheme.typography.bodyMedium,
            color = PlayVerseTheme.colors.textMuted,
        )
    }
}

@Composable
private fun TopBar(
    onSearchClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onCartClick: () -> Unit,
    cartCount: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandPill()
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSearchClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        IconButton(onClick = onFavoritesClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.cd_favorites),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        CartIconButton(count = cartCount, onClick = onCartClick)
    }
}

@Composable
private fun BrandPill(modifier: Modifier = Modifier) {
    // Decorative storefront switcher — non-functional until multi-storefront
    // support lands. Kept tappable so the affordance reads.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(PillShape)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .clickable(onClick = {})
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.top_brand),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_brand_dropdown),
            tint = PlayVerseTheme.colors.textSecondary,
            modifier = Modifier
                .padding(start = 4.dp)
                .size(18.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun HomeScreenPreview() {
    PlayVerseTheme {
        HomeScreen(onGameClick = {})
    }
}
