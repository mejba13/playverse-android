package com.playverse.app.ui.screens.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.R
import com.playverse.app.data.model.Game
import com.playverse.app.ui.components.GameListItem
import com.playverse.app.ui.components.PillTabRow
import com.playverse.app.ui.components.SectionHeader
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Search — query field + filter chips + debounced live results.
 *
 * UI flow:
 *  - Empty query, no filter: "Trending now" + onboarding empty panel.
 *  - Query OR filter: live results (or "no matches" empty state when both
 *    a query and filter narrow to zero hits).
 *
 * Filters work standalone — tapping "Indie" with no query browses the catalog
 * narrowed to indies. Combine query + filter for intersection.
 */
@Composable
fun SearchScreen(
    onGameClick: (Game) -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: SearchViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val filterLabels = SearchFilter.entries.map { stringResource(it.labelRes) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Text(
            text = stringResource(R.string.nav_search),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
        )

        SearchField(
            query = state.query,
            onQueryChange = viewModel::onQueryChanged,
            onClear = viewModel::clear,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(Modifier.height(16.dp))

        PillTabRow(
            labels = filterLabels,
            selectedIndex = SearchFilter.entries.indexOf(state.filter),
            onSelect = { index -> viewModel.setFilter(SearchFilter.entries[index]) },
        )

        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = state.showTrending,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "search-content-swap",
        ) { trendingMode ->
            if (trendingMode) {
                TrendingList(
                    games = state.trending,
                    onGameClick = onGameClick,
                    contentBottomPadding = contentBottomPadding,
                )
            } else {
                ResultsList(
                    query = state.query,
                    filterLabel = stringResource(state.filter.labelRes),
                    results = state.results,
                    onGameClick = onGameClick,
                    contentBottomPadding = contentBottomPadding,
                )
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = stringResource(R.string.search_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = PlayVerseTheme.colors.textMuted,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = PlayVerseTheme.colors.textSecondary,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = PlayVerseTheme.colors.textSecondary,
                    )
                }
            }
        },
        singleLine = true,
        shape = PillShape,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Medium,
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor   = PlayVerseTheme.colors.surfaceElevated,
            unfocusedContainerColor = PlayVerseTheme.colors.surfaceElevated,
            disabledContainerColor  = PlayVerseTheme.colors.surfaceElevated,
            focusedIndicatorColor   = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor  = Color.Transparent,
            errorIndicatorColor     = Color.Transparent,
            cursorColor             = MaterialTheme.colorScheme.primary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(PillShape),
    )
}

@Composable
private fun TrendingList(
    games: List<Game>,
    onGameClick: (Game) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    LazyColumn(
        contentPadding = contentBottomPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            EmptyStatePanel(
                title = stringResource(R.string.search_empty_title),
                subtitle = stringResource(R.string.search_empty_subtitle),
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
        item {
            SectionHeader(
                title = stringResource(R.string.search_section_trending),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        item { Spacer(Modifier.height(4.dp)) }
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

@Composable
private fun ResultsList(
    query: String,
    filterLabel: String,
    results: List<Game>,
    onGameClick: (Game) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    if (results.isEmpty()) {
        val needle = if (query.isNotEmpty()) query else filterLabel
        EmptyStatePanel(
            title = stringResource(R.string.search_no_results_title),
            subtitle = stringResource(R.string.search_no_results_subtitle, needle),
        )
        return
    }
    LazyColumn(
        contentPadding = contentBottomPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.search_section_results),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.search_results_count, results.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = PlayVerseTheme.colors.textMuted,
                )
            }
        }
        items(items = results, key = { it.id }) { game ->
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

@Composable
private fun EmptyStatePanel(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(PillShape)
                    .background(PlayVerseTheme.colors.surfaceElevated),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun SearchScreenPreview() {
    PlayVerseTheme { SearchScreen() }
}
