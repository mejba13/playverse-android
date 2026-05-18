package com.playverse.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.playverse.app.ui.theme.PlayVerseTheme

/**
 * Drop-in replacement for `AsyncImage` that guarantees no blank rectangles.
 *
 * While the network image loads, draws an animated violet shimmer over the
 * brand surface. If the request fails — or the URL is null/blank — draws a
 * subtle gradient with a small image glyph so the slot still reads as a
 * deliberate piece of artwork rather than a hole in the layout.
 */
@Composable
fun BrandedAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading  = { ShimmerSlot() },
        error    = { FallbackSlot() },
    )
}

@Composable
private fun ShimmerSlot() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val phase by transition.animateFloat(
        initialValue = -1f,
        targetValue  = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer-phase",
    )
    // Diagonal sweep of brand color over a darker base. The "+1f" offset gives
    // the gradient enough travel to enter from outside the box and exit cleanly.
    val base    = PlayVerseTheme.colors.surfaceElevated
    val accent  = PlayVerseTheme.colors.primaryBright.copy(alpha = 0.28f)
    val sweep = Brush.linearGradient(
        colors = listOf(base, accent, base),
        start  = Offset(x = phase * 400f,        y = 0f),
        end    = Offset(x = (phase + 1f) * 400f, y = 600f),
    )
    Box(modifier = Modifier
        .fillMaxSize()
        .background(base)
        .background(sweep))
}

@Composable
private fun FallbackSlot() {
    val base   = PlayVerseTheme.colors.surfaceElevated
    val accent = PlayVerseTheme.colors.primaryDeep.copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(base)
            .background(Brush.linearGradient(listOf(accent, base))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.30f),
            modifier = Modifier.size(28.dp),
        )
    }
}
