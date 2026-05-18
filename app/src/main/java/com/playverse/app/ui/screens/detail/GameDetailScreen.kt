package com.playverse.app.ui.screens.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playverse.app.R
import com.playverse.app.data.model.Review
import com.playverse.app.data.model.ReviewFilter
import com.playverse.app.data.model.ReviewSummary
import com.playverse.app.ui.components.HeroArtwork
import com.playverse.app.ui.components.PillTabRow
import com.playverse.app.ui.components.ReviewCard
import com.playverse.app.ui.components.ReviewSummaryCard
import com.playverse.app.ui.components.ScreenshotGallery
import com.playverse.app.ui.theme.PillShape
import com.playverse.app.ui.theme.PlayVerseTheme
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

/**
 * Game detail page.
 *
 * Vertical flow:
 *  1. Hero image (≈58% of screen height) with parallax + alpha dim on scroll.
 *  2. Title, ESRB row.
 *  3. About this game (description).
 *  4. Screenshots rail → full-screen viewer.
 *  5. Player reviews — summary card, filter pills, top reviews.
 *  6. Details grid.
 *  7. Sticky bottom action bar (Buy / Share + countdown) pinned above
 *     the bottom-nav inset.
 *
 * Favorites/ownership are sourced from [com.playverse.app.data.repo.GameRepository]
 * via the view-model, so tapping the heart instantly propagates to Library and Home.
 */
@Composable
fun GameDetailScreen(
    gameId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit = {},
    onShareClick: () -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: GameDetailViewModel = viewModel(factory = GameDetailViewModel.factory(gameId)),
) {
    val state by viewModel.state.collectAsState()
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val game = state.game ?: run {
        // Defensive — repository didn't have the id. Bounce back.
        LaunchedEffect(gameId) { onBack() }
        return
    }

    val configuration = LocalConfiguration.current
    val heroHeight = (configuration.screenHeightDp * 0.58f).dp
    val scrollState = rememberScrollState()

    // Parallax + scroll-driven hero treatment. Capped so the hero never
    // disappears completely — the title still sits over the bottom edge.
    val scrollPx by remember { derivedStateOf { scrollState.value.toFloat() } }
    val heroParallax by remember {
        derivedStateOf { min(scrollPx * 0.4f, 600f) }
    }
    val heroAlpha by remember {
        derivedStateOf {
            // Fade from 1.0 → 0.5 over the first 400px of scroll.
            (1f - (scrollPx / 400f).coerceIn(0f, 0.5f))
        }
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)) {

        Column(modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)) {

            // ── Hero ────────────────────────────────────────────────────
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)) {
                HeroArtwork(
                    imageUrl = game.heroUrl,
                    title    = game.title,
                    seed     = game.id.hashCode(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = -heroParallax
                            alpha = heroAlpha
                        },
                )
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(PlayVerseTheme.brushes.heroTopScrim))
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            0.55f to Color.Transparent,
                            1f to MaterialTheme.colorScheme.background,
                        )
                    ))
            }

            // ── Title + ESRB ────────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
                EsrbRow(rating = game.rating.label, descriptor = game.ratingDescriptor)
            }
            Spacer(Modifier.height(28.dp))

            // ── About this game ─────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionTitle(stringResource(R.string.detail_section_description))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = game.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PlayVerseTheme.colors.textSecondary,
                )
            }
            Spacer(Modifier.height(28.dp))

            // ── Screenshots ─────────────────────────────────────────────
            if (game.screenshots.isNotEmpty()) {
                Column {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionTitle(stringResource(R.string.detail_section_screenshots))
                    }
                    Spacer(Modifier.height(12.dp))
                    ScreenshotGallery(screenshots = game.screenshots)
                }
                Spacer(Modifier.height(28.dp))
            }

            // ── Reviews ─────────────────────────────────────────────────
            ReviewsBlock(
                summary  = state.reviewSummary,
                filter   = state.reviewFilter,
                reviews  = state.reviews,
                onFilter = viewModel::setReviewFilter,
            )
            Spacer(Modifier.height(28.dp))

            // ── Details grid ────────────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionTitle(stringResource(R.string.detail_section_details))
                Spacer(Modifier.height(10.dp))
                DetailGrid(
                    genre   = game.subtitle,
                    rating  = "${game.rating.label} · ${game.ratingDescriptor}",
                )
            }

            Spacer(Modifier.height(160.dp)) // breathing room above sticky bar
        }

        // ── Top overlay: back + favorite ────────────────────────────────
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleChip(onClick = onBack, contentDescription = stringResource(R.string.cd_back)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                )
            }
            FavoriteToggle(
                isFavorite = state.isFavorite,
                onClick = viewModel::toggleFavorite,
            )
        }

        // ── Sticky bottom action bar ────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            BuyActionBar(
                priceLabel = if (game.price == 0.0) null
                             else String.format(java.util.Locale.US, "$%.2f", game.price),
                isOwned    = state.isOwned,
                isInCart   = state.isInCart,
                onCtaClick = {
                    when {
                        state.isOwned   -> { /* Play — wire to launch flow later */ }
                        state.isInCart  -> onOpenCart()
                        else -> {
                            if (viewModel.toggleCart()) {
                                haptics.performHapticFeedback(
                                    androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                                )
                            }
                        }
                    }
                },
                onShareClick = onShareClick,
            )
            game.expiresAt?.let { CountdownStrip(expiresAt = it) }
            Spacer(Modifier.height(contentBottomPadding.calculateBottomPadding()))
        }
    }
}

@Composable
private fun ReviewsBlock(
    summary: ReviewSummary,
    filter: ReviewFilter,
    reviews: List<Review>,
    onFilter: (ReviewFilter) -> Unit,
) {
    val filterLabels = listOf(
        stringResource(R.string.detail_reviews_filter_helpful),
        stringResource(R.string.detail_reviews_filter_recent),
        stringResource(R.string.detail_reviews_filter_critical),
    )
    val selectedIndex = ReviewFilter.entries.indexOf(filter)

    Column {
        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionTitle(stringResource(R.string.detail_section_reviews))
        }
        Spacer(Modifier.height(12.dp))

        if (reviews.isEmpty()) {
            Text(
                text = stringResource(R.string.detail_reviews_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = PlayVerseTheme.colors.textMuted,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            return@Column
        }

        ReviewSummaryCard(
            summary = summary,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(16.dp))

        PillTabRow(
            labels = filterLabels,
            selectedIndex = selectedIndex,
            onSelect = { index -> onFilter(ReviewFilter.entries[index]) },
        )
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            reviews.take(3).forEach { review ->
                ReviewCard(review = review)
            }
            Text(
                text = stringResource(R.string.detail_reviews_see_all),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun DetailGrid(genre: String, rating: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DetailRow(stringResource(R.string.detail_genre), genre)
        DetailRow(stringResource(R.string.detail_publisher), stringResource(R.string.detail_publisher_value))
        DetailRow(stringResource(R.string.cd_esrb_badge), rating)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = PlayVerseTheme.colors.textMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Composable
private fun EsrbRow(rating: String, descriptor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(PlayVerseTheme.colors.surfaceElevated, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = stringResource(R.string.cd_esrb_badge),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(14.dp),
            )
        }
        Spacer(Modifier.size(8.dp))
        Text(
            text = stringResource(R.string.detail_rating_format, rating, descriptor),
            style = MaterialTheme.typography.bodyLarge,
            color = PlayVerseTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun BuyActionBar(
    priceLabel: String?,
    isOwned: Boolean,
    isInCart: Boolean,
    onCtaClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, MaterialTheme.colorScheme.background)
                )
            )
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val ctaText = when {
            isOwned          -> stringResource(R.string.cta_play)
            isInCart         -> stringResource(R.string.cta_in_cart)
            priceLabel != null -> "${stringResource(R.string.cta_add_to_cart)}   ·   $priceLabel"
            else             -> stringResource(R.string.cta_add_to_cart)
        }
        Button(
            onClick = onCtaClick,
            shape = PillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor   = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
        ) {
            Text(
                text = ctaText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
        IconButton(
            onClick = onShareClick,
            modifier = Modifier
                .size(56.dp)
                .background(PlayVerseTheme.colors.surfaceElevated, CircleShape),
        ) {
            Icon(
                imageVector = Icons.Outlined.IosShare,
                contentDescription = stringResource(R.string.cd_share),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun CountdownStrip(expiresAt: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(expiresAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val remaining = max(0L, expiresAt - now)
    val totalSeconds = remaining / 1000
    val hours   = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val formatted = "%02d:%02d:%02d".format(hours, minutes, seconds)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PlayVerseTheme.colors.surfaceElevated)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.detail_countdown_format, formatted),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun CircleChip(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)),
    ) {
        content()
    }
    // contentDescription is supplied by the caller-provided Icon inside `content`.
    @Suppress("UNUSED_EXPRESSION") contentDescription
}

@Composable
private fun FavoriteToggle(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(onClick = onClick) {
            AnimatedVisibility(visible = isFavorite, enter = fadeIn(), exit = fadeOut()) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = stringResource(R.string.cd_favorite_toggle),
                    tint = PlayVerseTheme.colors.accentRed,
                )
            }
            AnimatedVisibility(visible = !isFavorite, enter = fadeIn(), exit = fadeOut()) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite_toggle),
                    tint = Color.White,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380, heightDp = 800)
@Composable
private fun GameDetailScreenPreview() {
    PlayVerseTheme {
        GameDetailScreen(gameId = "g4", onBack = {})
    }
}
