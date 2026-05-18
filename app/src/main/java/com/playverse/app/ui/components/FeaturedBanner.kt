package com.playverse.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playverse.app.data.model.Banner
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

/**
 * Featured banner pager.
 *
 * Each page is 16:9 with the next page peeking on the right; trailing content
 * padding leaves room for the peek, and 12dp `pageSpacing` puts air between
 * cards. Auto-advances every [autoAdvanceMillis], pausing while the user is
 * actively dragging. Page indicators sit below the pager as elongated pill
 * dots — the active dot stretches and brightens.
 *
 * The page that is *not* current is faded to 0.78 alpha to softly de-emphasize
 * it relative to the centered card, giving the row depth without parallax math.
 */
@Composable
fun FeaturedBanner(
    banners: List<Banner>,
    onBannerClick: (Banner) -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState(pageCount = { banners.size }),
    contentPadding: PaddingValues = PaddingValues(start = 20.dp, end = 44.dp),
    autoAdvanceMillis: Long = 5_000L,
) {
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    // Auto-advance pauses while the user touches the pager — `animateScrollToPage`
    // gives the swap a smooth glide rather than an abrupt jump.
    LaunchedEffect(banners.size, autoAdvanceMillis, isDragged) {
        if (banners.size <= 1 || isDragged) return@LaunchedEffect
        while (true) {
            delay(autoAdvanceMillis)
            if (isDragged) continue
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    androidx.compose.foundation.layout.Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = contentPadding,
            pageSpacing = 12.dp,
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) +
                pagerState.currentPageOffsetFraction).absoluteValue
            val cardAlpha by animateFloatAsState(
                targetValue = lerp(0.78f, 1f, 1f - pageOffset.coerceIn(0f, 1f)),
                animationSpec = spring(),
                label = "banner-alpha",
            )
            Box(modifier = Modifier.alpha(cardAlpha)) {
                BannerCard(
                    banner = banners[page],
                    onClick = { onBannerClick(banners[page]) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PageIndicator(
            pageCount = banners.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}

@Composable
private fun BannerCard(banner: Banner, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(PlayVerseShapes.large)
            .background(PlayVerseTheme.colors.surfaceElevated)
            .pressableScale(onClick = onClick)
            .semantics { contentDescription = "${banner.badge}: ${banner.tagline}" },
    ) {
        BrandedAsyncImage(
            model = banner.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Heavy bottom scrim + soft top scrim so badge + tagline both read
        // independent of artwork.
        Box(modifier = Modifier
            .fillMaxSize()
            .background(PlayVerseTheme.brushes.heroTopScrim))
        Box(modifier = Modifier
            .fillMaxSize()
            .background(PlayVerseTheme.brushes.heroBottomScrim))

        BadgeLabel(
            text = banner.badge,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
        )
        Text(
            text = banner.tagline,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                letterSpacing = 0.4.sp,
            ),
            color = Color.White,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 18.dp, vertical = 16.dp),
        )
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            val width by animateDpAsState(
                targetValue = if (active) 22.dp else 6.dp,
                animationSpec = spring(),
                label = "dot-width",
            )
            Box(
                modifier = Modifier
                    .size(width = width, height = 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.primary
                        else PlayVerseTheme.colors.divider
                    ),
            )
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380)
@Composable
private fun FeaturedBannerPreview() {
    PlayVerseTheme {
        FeaturedBanner(
            banners = listOf(
                Banner("p1", "Hot Picks", "LIMITED-TIME DISCOUNTS AWAIT!",
                    "https://picsum.photos/seed/preview/600/340"),
                Banner("p2", "Hot Picks", "PIXEL HEROES UNLEASHED!",
                    "https://picsum.photos/seed/preview2/600/340"),
                Banner("p3", "Hot Picks", "EPIC SUMMER SALE NOW",
                    "https://picsum.photos/seed/preview3/600/340"),
            ),
            onBannerClick = {},
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}
