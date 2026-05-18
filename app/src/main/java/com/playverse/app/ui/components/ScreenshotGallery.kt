package com.playverse.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.playverse.app.R
import com.playverse.app.ui.theme.PlayVerseShapes
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Horizontal screenshot rail used on the Detail page. Each tile is 16:9 and
 * sized so ~2.4 shots fit on a 380dp screen; tapping any tile opens the
 * full-screen [ScreenshotViewer] starting on that page.
 */
@Composable
fun ScreenshotGallery(
    screenshots: List<String>,
    modifier: Modifier = Modifier,
    tileHeight: Dp = 140.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    if (screenshots.isEmpty()) return

    var viewerIndex by remember { mutableStateOf<Int?>(null) }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(screenshots) { index, url ->
            Box(
                modifier = Modifier
                    .height(tileHeight)
                    .aspectRatio(16f / 9f)
                    .clip(PlayVerseShapes.medium)
                    .background(PlayVerseTheme.colors.surfaceElevated)
                    .pressableScale(onClick = { viewerIndex = index }),
            ) {
                BrandedAsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    val activeIndex = viewerIndex
    AnimatedVisibility(visible = activeIndex != null, enter = fadeIn(), exit = fadeOut()) {
        if (activeIndex != null) {
            ScreenshotViewer(
                screenshots = screenshots,
                startIndex = activeIndex,
                onDismiss = { viewerIndex = null },
            )
        }
    }
}

/**
 * Full-screen overlay viewer. Hosts a [HorizontalPager] over all screenshots
 * with pinch-to-zoom + pan + double-tap toggle on each page, a "3 / 5" counter,
 * and a close button. System back also dismisses.
 */
@Composable
fun ScreenshotViewer(
    screenshots: List<String>,
    startIndex: Int,
    onDismiss: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onDismiss)

    val pagerState = rememberPagerState(initialPage = startIndex) { screenshots.size }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            ZoomableImage(url = screenshots[page], resetKey = pagerState.currentPage to page)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.cd_close_viewer),
                    tint = Color.White,
                )
            }
            Text(
                text = "${pagerState.currentPage + 1} / ${screenshots.size}",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

/**
 * Zoom + pan handler bound to a single image. Scale is clamped to [1f, 4f];
 * translation is clamped so the image edges don't leave the viewport when
 * zoomed. Double-tap toggles between 1× and 2×. Zoom and pan state reset
 * whenever [resetKey] changes (i.e. the active pager page).
 */
@Composable
private fun ZoomableImage(url: String, resetKey: Any) {
    var scale   by remember(resetKey) { mutableFloatStateOf(1f) }
    var offsetX by remember(resetKey) { mutableFloatStateOf(0f) }
    var offsetY by remember(resetKey) { mutableFloatStateOf(0f) }
    var boxW    by remember(resetKey) { mutableStateOf(0) }
    var boxH    by remember(resetKey) { mutableStateOf(0) }

    LaunchedEffect(resetKey) {
        scale = 1f; offsetX = 0f; offsetY = 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { boxW = it.width; boxH = it.height }
            .pointerInput(resetKey) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 4f)
                    val maxOffsetX = ((boxW * (newScale - 1f)) / 2f).coerceAtLeast(0f)
                    val maxOffsetY = ((boxH * (newScale - 1f)) / 2f).coerceAtLeast(0f)
                    scale   = newScale
                    offsetX = (offsetX + pan.x).coerceIn(-maxOffsetX, maxOffsetX)
                    offsetY = (offsetY + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                }
            }
            .pointerInput(resetKey) {
                detectTapGestures(onDoubleTap = {
                    if (scale > 1f) {
                        scale = 1f; offsetX = 0f; offsetY = 0f
                    } else {
                        scale = 2f
                    }
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        BrandedAsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY,
                ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0714, widthDp = 380)
@Composable
private fun ScreenshotGalleryPreview() {
    PlayVerseTheme {
        ScreenshotGallery(
            screenshots = listOf(
                "https://picsum.photos/seed/s1/600/340",
                "https://picsum.photos/seed/s2/600/340",
                "https://picsum.photos/seed/s3/600/340",
            ),
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}
