package com.playverse.app.ui.screens.library

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.R
import com.playverse.app.data.model.Game
import com.playverse.app.ui.components.GameListItem
import com.playverse.app.ui.components.PillTabRow
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Library — Wishlist (favorites) + Owned tabs. Both lists derive from the
 * shared repository state, so favorites added from Detail or Home appear
 * here without manual refresh.
 */
@Composable
fun LibraryScreen(
    onGameClick: (Game) -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: LibraryViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val tabLabels = LibraryTab.entries.map { stringResource(it.labelRes) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Text(
            text = stringResource(R.string.library_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
        )

        PillTabRow(
            labels = tabLabels,
            selectedIndex = state.selectedTab.ordinal,
            onSelect = { viewModel.selectTab(LibraryTab.entries[it]) },
        )
        Spacer(Modifier.height(20.dp))

        AnimatedContent(
            targetState = state.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "library-tab-swap",
        ) { tab ->
            when (tab) {
                LibraryTab.Wishlist -> LibraryList(
                    games = state.wishlist,
                    emptyIcon = Icons.Outlined.FavoriteBorder,
                    emptyTitle = stringResource(R.string.library_empty_wishlist_title),
                    emptySubtitle = stringResource(R.string.library_empty_wishlist_subtitle),
                    onGameClick = onGameClick,
                    contentBottomPadding = contentBottomPadding,
                )
                LibraryTab.Owned -> LibraryList(
                    games = state.owned,
                    emptyIcon = Icons.AutoMirrored.Outlined.LibraryBooks,
                    emptyTitle = stringResource(R.string.library_empty_owned_title),
                    emptySubtitle = stringResource(R.string.library_empty_owned_subtitle),
                    onGameClick = onGameClick,
                    contentBottomPadding = contentBottomPadding,
                )
            }
        }
    }
}

@Composable
private fun LibraryList(
    games: List<Game>,
    emptyIcon: ImageVector,
    emptyTitle: String,
    emptySubtitle: String,
    onGameClick: (Game) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    if (games.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 48.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(PillShape)
                        .background(PlayVerseTheme.colors.surfaceElevated),
                ) {
                    Icon(
                        imageVector = emptyIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = emptyTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = emptySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlayVerseTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = contentBottomPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        items(items = games, key = { it.id }) { game ->
            GameListItem(
                game = game,
                onClick = { onGameClick(game) },
                onBuyClick = { onGameClick(game) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 700)
@Composable
private fun LibraryScreenPreview() {
    PlayVerseTheme { LibraryScreen() }
}
